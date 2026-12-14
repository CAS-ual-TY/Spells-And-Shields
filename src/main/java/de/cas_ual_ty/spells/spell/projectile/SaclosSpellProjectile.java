package de.cas_ual_ty.spells.spell.projectile;

import de.cas_ual_ty.spells.registers.BuiltInRegisters;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.action.variable.UnpackTagAction;
import de.cas_ual_ty.spells.spell.context.BuiltinTargetGroups;
import de.cas_ual_ty.spells.spell.target.Target;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * A projectile guided by SACLOS (semi-automatic command to line of sight): it steers itself onto the line of sight of
 * its guide (from the guide's eyes along its look direction), so it flies wherever the guide looks.
 * <p>
 * Every tick (server side) the projectile aims at a point on the line of sight a bit ahead of its own projection onto
 * that line, and turns towards it by at most {@link #turnRate} degrees, keeping its speed. The point is one turning
 * radius ({@code speed / turn rate}) ahead, which joins the line smoothly without overshooting.
 * <p>
 * Guidance is lost for good (the projectile then flies straight on) if the guide is gone, dead or in another
 * dimension, further away than {@link #maxRange}, or looks away from the projectile by more than {@link #maxAngle}
 * degrees.
 */
public class SaclosSpellProjectile extends SpellProjectile
{
    protected UUID guideUUID;
    protected Entity cachedGuide;

    // max turn per tick, in degrees
    protected float turnRate;
    protected double maxRange;
    // max angle between the guide's look direction and the direction from the guide to the projectile, in degrees; >= 180 disables the check
    protected double maxAngle = 180D;
    protected String guidanceLostActivation = "";
    protected boolean guided = true;

    public SaclosSpellProjectile(EntityType<? extends SaclosSpellProjectile> entityType, Level level)
    {
        super(entityType, level);
    }

    public SaclosSpellProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, Level level, SpellInstance spell, int timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, ParticleOptions particle)
    {
        super(entityType, level, spell, timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle);
    }

    public void setGuidance(Entity guide, float turnRate, double maxRange, double maxAngle, String guidanceLostActivation)
    {
        this.guideUUID = guide.getUUID();
        this.cachedGuide = guide;
        this.turnRate = turnRate;
        this.maxRange = maxRange;
        this.maxAngle = maxAngle;
        this.guidanceLostActivation = guidanceLostActivation;
        this.guided = true;
    }

    @Override
    public void tick()
    {
        if(guided && !level().isClientSide())
        {
            guide();
        }

        super.tick();
    }

    protected void guide()
    {
        Entity guide = getGuide();

        if(guide == null || guide.isRemoved() || guide.level() != level() || (guide instanceof LivingEntity living && living.isDeadOrDying()))
        {
            loseGuidance();
            return;
        }

        Vec3 origin = guide.getEyePosition();
        Vec3 look = guide.getLookAngle().normalize();
        Vec3 position = position();
        Vec3 relative = position.subtract(origin);
        double distance = relative.length();

        if(distance > maxRange)
        {
            loseGuidance();
            return;
        }

        if(maxAngle < 180D && distance > 1.0E-6D)
        {
            double angle = Math.toDegrees(Math.acos(Mth.clamp(relative.dot(look) / distance, -1D, 1D)));

            if(angle > maxAngle)
            {
                loseGuidance();
                return;
            }
        }

        Vec3 motion = getDeltaMovement();
        double speed = motion.length();
        double maxTurn = Math.toRadians(turnRate);

        if(speed < 1.0E-6D || maxTurn <= 0D)
        {
            return;
        }

        // aim one turning radius ahead of the projectile's projection onto the line of sight
        double lookahead = Math.max(1D, speed / maxTurn);
        double projection = Math.max(0D, relative.dot(look));
        Vec3 aim = origin.add(look.scale(projection + lookahead));
        Vec3 desired = aim.subtract(position);

        if(desired.lengthSqr() < 1.0E-12D)
        {
            return;
        }

        Vec3 direction = rotateTowards(motion.scale(1D / speed), desired.normalize(), maxTurn);
        setDeltaMovement(direction.scale(speed));
        hasImpulse = true;
    }

    /**
     * Rotates the unit vector {@code from} towards the unit vector {@code to} by at most {@code maxAngle} radians.
     */
    protected static Vec3 rotateTowards(Vec3 from, Vec3 to, double maxAngle)
    {
        double angle = Math.acos(Mth.clamp(from.dot(to), -1D, 1D));

        if(angle <= maxAngle)
        {
            return to;
        }

        double sin = Math.sin(angle);

        if(sin < 1.0E-6D)
        {
            // exactly opposite: any perpendicular direction is as good as another
            Vec3 perpendicular = from.cross(Math.abs(from.y) < 0.99D ? new Vec3(0D, 1D, 0D) : new Vec3(1D, 0D, 0D)).normalize();
            return from.scale(Math.cos(maxAngle)).add(perpendicular.scale(Math.sin(maxAngle))).normalize();
        }

        // spherical interpolation by maxAngle
        double a = Math.sin(angle - maxAngle) / sin;
        double b = Math.sin(maxAngle) / sin;
        return from.scale(a).add(to.scale(b)).normalize();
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
    public Entity getGuide()
    {
        if(cachedGuide != null && !cachedGuide.isRemoved())
        {
            return cachedGuide;
        }
        else if(guideUUID != null && level() instanceof ServerLevel serverLevel)
        {
            return cachedGuide = serverLevel.getEntity(guideUUID);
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

        if(guideUUID != null)
        {
            nbt.putUUID("Guide", guideUUID);
        }

        nbt.putFloat("TurnRate", turnRate);
        nbt.putDouble("MaxRange", maxRange);
        nbt.putDouble("MaxAngle", maxAngle);
        nbt.putString("GuidanceLostActivation", guidanceLostActivation);
        nbt.putBoolean("Guided", guided);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt)
    {
        super.readAdditionalSaveData(nbt);

        if(nbt.hasUUID("Guide"))
        {
            guideUUID = nbt.getUUID("Guide");
        }

        turnRate = nbt.getFloat("TurnRate");
        maxRange = nbt.getDouble("MaxRange");
        maxAngle = nbt.getDouble("MaxAngle");
        guidanceLostActivation = nbt.getString("GuidanceLostActivation");
        guided = nbt.getBoolean("Guided");
    }

    public static SaclosSpellProjectile shoot(Level level0, Vec3 position, Vec3 direction, Entity guide, SpellInstance spell, float velocity, int timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, ParticleOptions particle, float turnRate, double maxRange, double maxAngle, String guidanceLostActivation)
    {
        if(level0 instanceof ServerLevel level)
        {
            SaclosSpellProjectile projectile = new SaclosSpellProjectile(BuiltInRegisters.SACLOS_SPELL_PROJECTILE.get(), level, spell, timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle);
            projectile.setOwner(guide);
            projectile.setGuidance(guide, turnRate, maxRange, maxAngle, guidanceLostActivation);

            projectile.moveTo(position.x, position.y, position.z, 0F, 0F);
            projectile.shoot(direction.x, direction.y, direction.z, velocity, 0F);

            projectile.lockRotationToVelocity();

            level.addFreshEntity(projectile);

            return projectile;
        }

        return null;
    }

    public static SaclosSpellProjectile shoot(Entity guide, SpellInstance spell, float velocity, int timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, ParticleOptions particle, float turnRate, double maxRange, double maxAngle, String guidanceLostActivation)
    {
        return shoot(guide.level(), guide.getEyePosition(), guide.getLookAngle().normalize(), guide, spell, velocity, timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle, turnRate, maxRange, maxAngle, guidanceLostActivation);
    }
}
