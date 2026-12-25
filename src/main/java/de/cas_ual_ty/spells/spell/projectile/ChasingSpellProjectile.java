package de.cas_ual_ty.spells.spell.projectile;

import de.cas_ual_ty.spells.registers.BuiltInRegisters;
import de.cas_ual_ty.spells.spell.SpellInstance;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

public class ChasingSpellProjectile extends SpellProjectile
{
    protected UUID targetUUID;
    protected Entity cachedTarget;

    public ChasingSpellProjectile(EntityType<? extends ChasingSpellProjectile> entityType, Level level)
    {
        super(entityType, level);
    }

    public ChasingSpellProjectile(EntityType<? extends AbstractHurtingProjectile> pEntityType, Level pLevel, SpellInstance spell, int timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, ParticleOptions particle)
    {
        super(pEntityType, pLevel, spell, timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle);
    }

    public void setOwnerAndTarget(Entity owner, Entity target)
    {
        setOwner(owner);
        setTarget(target);
    }

    public void chase(float velocity)
    {
        Vec3 direction = HomingSpellProjectile.aimPosition(cachedTarget).subtract(position()).normalize();
        shoot(direction.x, direction.y, direction.z, velocity, 0F);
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
        Entity target = getTarget();

        // same conditions as HomingSpellProjectile
        if(target != null && !target.isRemoved() && target.level() == level() && !(target instanceof LivingEntity living && living.isDeadOrDying()))
        {
            Vec3 movement = getDeltaMovement();
            chase((float) movement.length());
        }

        super.tick();
    }

    public void setTarget(Entity target)
    {
        targetUUID = target.getUUID();
        cachedTarget = target;
    }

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

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound)
    {
        super.addAdditionalSaveData(pCompound);

        if(targetUUID != null)
        {
            pCompound.putUUID("Target", targetUUID);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound)
    {
        super.readAdditionalSaveData(pCompound);

        if(pCompound.hasUUID("Target"))
        {
            targetUUID = pCompound.getUUID("Target");
        }
    }

    public static ChasingSpellProjectile chase(Level level0, Vec3 position, @Nullable Entity source, Entity target, SpellInstance spell, float velocity, int timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, ParticleOptions particle)
    {
        if(level0 instanceof ServerLevel level)
        {
            Vec3 direction = HomingSpellProjectile.aimPosition(target).subtract(position).normalize();

            ChasingSpellProjectile projectile = new ChasingSpellProjectile(BuiltInRegisters.CHASING_SPELL_PROJECTILE.get(), level, spell, timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle);
            projectile.setOwnerAndTarget(source, target);

            projectile.moveTo(position.x, position.y, position.z, 0F, 0F);
            projectile.shoot(direction.x, direction.y, direction.z, velocity, 0F);

            projectile.lockRotationToVelocity();

            level.addFreshEntity(projectile);

            return projectile;
        }

        return null;
    }

    public static ChasingSpellProjectile chase(Entity source, Entity target, SpellInstance spell, float velocity, int timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, ParticleOptions particle)
    {
        return chase(source.level(), source.getEyePosition(), source, target, spell, velocity, timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle);
    }
}
