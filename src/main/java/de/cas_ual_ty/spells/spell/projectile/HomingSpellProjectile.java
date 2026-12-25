package de.cas_ual_ty.spells.spell.projectile;

import de.cas_ual_ty.spells.registers.BuiltInRegisters;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.action.variable.UnpackTagAction;
import de.cas_ual_ty.spells.spell.context.BuiltinTargetGroups;
import de.cas_ual_ty.spells.spell.target.Target;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * A projectile that homes in on a target by leading it: it flies towards where the target will be when the
 * projectile arrives (intercept point), not where the target is now.
 * <p>
 * Every tick (server side) the intercept point is estimated in two steps: assume the target keeps its current motion,
 * {@code intercept = target + time * targetMotion}, with {@code time = distance to intercept / speed}, starting from
 * {@code time = 0}. The projectile then turns towards it by at most {@link #turnRate} degrees, keeping its speed.
 * <p>
 * The target's motion is measured by the projectile itself (its position change per tick, smoothed), since the server
 * side motion of players is not reliable (players move themselves on the client).
 * <p>
 * Homing is lost for good (the projectile then flies straight on) if the target is gone, dead or in another
 * dimension.
 */
public class HomingSpellProjectile extends SpellProjectile
{
    /** How much of the newly measured target motion goes into the smoothed one each tick. */
    protected static final double MOTION_SMOOTHING = 0.5D;

    protected UUID targetUUID;
    protected Entity cachedTarget;

    // max turn per tick, in degrees
    protected float turnRate;
    protected String guidanceLostActivation = "";
    protected boolean guided = true;

    @Nullable
    protected Vec3 lastTargetPosition;
    protected Vec3 targetMotion = Vec3.ZERO;

    public HomingSpellProjectile(EntityType<? extends HomingSpellProjectile> entityType, Level level)
    {
        super(entityType, level);
    }

    public HomingSpellProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, Level level, SpellInstance spell, int timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, ParticleOptions particle)
    {
        super(entityType, level, spell, timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle);
    }

    public void setHoming(Entity target, float turnRate, String guidanceLostActivation)
    {
        this.targetUUID = target.getUUID();
        this.cachedTarget = target;
        this.turnRate = turnRate;
        this.guidanceLostActivation = guidanceLostActivation;
        this.guided = true;
        this.lastTargetPosition = aimPosition(target);
        this.targetMotion = Vec3.ZERO;
    }

    /** No slowdown in water: it adds up every tick and is never regained, so the projectile would get stuck. */
    @Override
    protected float getLiquidInertia()
    {
        return getInertia();
    }

    @Override
    public void tick()
    {
        if(guided && !level().isClientSide())
        {
            home();
        }

        super.tick();
    }

    protected void home()
    {
        Entity target = getTarget();

        if(target == null || target.isRemoved() || target.level() != level() || (target instanceof LivingEntity living && living.isDeadOrDying()))
        {
            loseGuidance();
            return;
        }

        Vec3 targetPosition = aimPosition(target);

        if(lastTargetPosition != null)
        {
            Vec3 measured = targetPosition.subtract(lastTargetPosition);
            targetMotion = targetMotion.scale(1D - MOTION_SMOOTHING).add(measured.scale(MOTION_SMOOTHING));
        }

        lastTargetPosition = targetPosition;

        Vec3 motion = getDeltaMovement();
        double speed = motion.length();
        double maxTurn = Math.toRadians(turnRate);

        if(speed < 1.0E-6D || maxTurn <= 0D)
        {
            return;
        }

        Vec3 desired = intercept(position(), speed, targetPosition, targetMotion).subtract(position());

        if(desired.lengthSqr() < 1.0E-12D)
        {
            return;
        }

        Vec3 direction = rotateTowards(motion.scale(1D / speed), desired.normalize(), maxTurn);
        setDeltaMovement(direction.scale(speed));
        hasImpulse = true;
    }

    /**
     * Where to fly to hit a target at {@code targetPosition} moving by {@code targetMotion} per tick, with
     * {@code speed} blocks per tick: two refinement steps, starting at the target's current position.
     */
    public static Vec3 intercept(Vec3 projectilePosition, double speed, Vec3 targetPosition, Vec3 targetMotion)
    {
        double time = 0D;
        Vec3 intercept = targetPosition;

        for(int i = 0; i < 2; i++)
        {
            intercept = targetPosition.add(targetMotion.scale(time));
            time = intercept.distanceTo(projectilePosition) / speed;
        }

        return intercept;
    }

    /** The point of the target to aim at: the center of its bounding box. */
    public static Vec3 aimPosition(Entity target)
    {
        return target.getBoundingBox().getCenter();
    }

    protected void loseGuidance()
    {
        guided = false;

        if(spell != null && !guidanceLostActivation.isEmpty())
        {
            spell.forceRun(level(), getPlayerOwner(), guidanceLostActivation, (ctx) ->
            {
                UnpackTagAction.unpackCapturedVariables(ctx, capturedVariables);
                ctx.getOrCreateTargetGroup(BuiltinTargetGroups.PROJECTILE.targetGroup).addTargets(Target.of(this));
            });
        }
    }

    @Nullable
    public Entity getTarget()
    {
        if(cachedTarget != null && !cachedTarget.isRemoved())
        {
            return cachedTarget;
        }
        else if(targetUUID != null && level() instanceof ServerLevel serverLevel)
        {
            return cachedTarget = serverLevel.getEntity(targetUUID);
        }
        else
        {
            return null;
        }
    }

    public boolean isGuided()
    {
        return guided;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt)
    {
        super.addAdditionalSaveData(nbt);

        if(targetUUID != null)
        {
            nbt.putUUID("Target", targetUUID);
        }

        nbt.putFloat("TurnRate", turnRate);
        nbt.putString("GuidanceLostActivation", guidanceLostActivation);
        nbt.putBoolean("Guided", guided);
        nbt.put("TargetMotion", newDoubleList(targetMotion.x, targetMotion.y, targetMotion.z));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt)
    {
        super.readAdditionalSaveData(nbt);

        if(nbt.hasUUID("Target"))
        {
            targetUUID = nbt.getUUID("Target");
        }

        turnRate = nbt.getFloat("TurnRate");
        guidanceLostActivation = nbt.getString("GuidanceLostActivation");
        guided = nbt.getBoolean("Guided");

        ListTag motion = nbt.getList("TargetMotion", Tag.TAG_DOUBLE);
        targetMotion = motion.size() == 3 ? new Vec3(motion.getDouble(0), motion.getDouble(1), motion.getDouble(2)) : Vec3.ZERO;
        // the target may have moved while this was unloaded: start measuring anew
        lastTargetPosition = null;
    }

    /**
     * Spawns a homing projectile at {@code position} that starts flying towards the target (its current position).
     */
    public static HomingSpellProjectile home(Level level0, Vec3 position, Entity target, SpellInstance spell, float velocity, int timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, ParticleOptions particle, float turnRate, String guidanceLostActivation)
    {
        if(level0 instanceof ServerLevel level)
        {
            Vec3 direction = aimPosition(target).subtract(position);

            if(direction.lengthSqr() < 1.0E-12D)
            {
                direction = new Vec3(0D, 1D, 0D);
            }

            direction = direction.normalize();

            HomingSpellProjectile projectile = new HomingSpellProjectile(BuiltInRegisters.HOMING_SPELL_PROJECTILE.get(), level, spell, timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle);
            projectile.setHoming(target, turnRate, guidanceLostActivation);

            projectile.moveTo(position.x, position.y, position.z, 0F, 0F);
            projectile.shoot(direction.x, direction.y, direction.z, velocity, 0F);

            projectile.lockRotationToVelocity();

            level.addFreshEntity(projectile);

            return projectile;
        }

        return null;
    }
}
