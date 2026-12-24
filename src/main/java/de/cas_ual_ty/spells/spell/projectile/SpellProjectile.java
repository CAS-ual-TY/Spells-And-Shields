package de.cas_ual_ty.spells.spell.projectile;

import de.cas_ual_ty.spells.progression.FullSpellNodeId;
import de.cas_ual_ty.spells.registers.BuiltInRegisters;
import de.cas_ual_ty.spells.registers.SpellTrees;
import de.cas_ual_ty.spells.registers.Spells;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.action.variable.UnpackTagAction;
import de.cas_ual_ty.spells.spell.context.BuiltinTargetGroups;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.target.Target;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SpellProjectile extends AbstractHurtingProjectile
{
    protected SpellInstance spell;

    protected int timeout;

    protected String blockHitActivation;
    protected String entityHitActivation;
    protected String timeoutActivation;

    protected ParticleOptions particle;

    // variables packed at shoot time (see PackTagAction#packCapturedVariables), restored in every hit/timeout activation
    protected CompoundTag capturedVariables = new CompoundTag();

    // optional activation run on every end of the flight (entity hit, block hit, timeout) in addition to the specific one,
    // with hit_position always set - so a spell can react to "the projectile is done" in one place
    protected String hitActivation = "";

    // pulled down by this much every tick (blocks/tick²), synced so the client predicts the same curve
    protected static final EntityDataAccessor<Float> GRAVITY = SynchedEntityData.defineId(SpellProjectile.class, EntityDataSerializers.FLOAT);

    public SpellProjectile(EntityType<? extends SpellProjectile> entityType, Level level)
    {
        this(entityType, level, null, -1, null, null, null, null);
    }

    public SpellProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, Level pLevel, SpellInstance spell, int timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, ParticleOptions particle)
    {
        super(entityType, pLevel);
        this.spell = spell;
        this.timeout = timeout;
        this.blockHitActivation = blockHitActivation;
        this.entityHitActivation = entityHitActivation;
        this.timeoutActivation = timeoutActivation;
        this.particle = particle;
        this.accelerationPower = 0;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(GRAVITY, 0F);
    }

    public float getProjectileGravity()
    {
        return entityData.get(GRAVITY);
    }

    public void setProjectileGravity(float gravity)
    {
        entityData.set(GRAVITY, gravity);
    }

    @Override
    protected float getInertia()
    {
        return 1F;
    }

    @Override
    protected ParticleOptions getTrailParticle()
    {
        return this.particle;
    }

    @Override
    public void tick()
    {
        float gravity = getProjectileGravity();

        if(gravity != 0F)
        {
            setDeltaMovement(getDeltaMovement().add(0D, -gravity, 0D));
        }

        super.tick();

        lockRotationToVelocity();

        // removed: it hit something this very tick, the flight has already ended
        if(spell != null && !level().isClientSide() && !isRemoved())
        {
            if(tickCount >= timeout)
            {
                spell.forceRun(level(), getPlayerOwner(), timeoutActivation, (ctx) ->
                {
                    UnpackTagAction.unpackCapturedVariables(ctx, capturedVariables);
                    activateHit(ctx);
                    ctx.getOrCreateTargetGroup(BuiltinTargetGroups.HIT_POSITION.targetGroup).addTargets(Target.of(level(), position()));
                    ctx.getOrCreateTargetGroup(BuiltinTargetGroups.PROJECTILE.targetGroup).addTargets(Target.of(this));
                });
                discard();
            }
        }
    }

    /**
     * AbstractHurtingProjectile#tick() drags xRot/yRot towards its own atan2 convention every tick, which doesn't
     * match Entity#getViewYRot/getViewXRot's look-direction convention - re-lock to the real heading instead.
     * Called every tick, and synchronously right after {@link #shoot} so rotation is already correct before the
     * first tick (eg. for a particle emitter's one-time {@code initial_position} evaluation).
     */
    /**
     * Rotates the unit vector {@code from} towards the unit vector {@code to} by at most {@code maxAngle} radians.
     */
    public static Vec3 rotateTowards(Vec3 from, Vec3 to, double maxAngle)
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

    protected void lockRotationToVelocity()
    {
        Vec3 motion = getDeltaMovement();
        if(motion.lengthSqr() > 0.0D)
        {
            double horizontalDistance = motion.horizontalDistance();
            setYRot((float) (Mth.atan2(-motion.x, motion.z) * 180.0F / (float) Math.PI));
            setXRot((float) (Mth.atan2(-motion.y, horizontalDistance) * 180.0F / (float) Math.PI));
            yRotO = getYRot();
            xRotO = getXRot();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult)
    {
        if(spell != null && !level().isClientSide() && !(entityHitResult.getEntity() instanceof SpellProjectile))
        {
            spell.forceRun(level(), getPlayerOwner(), entityHitActivation, (ctx) ->
            {
                UnpackTagAction.unpackCapturedVariables(ctx, capturedVariables);
                activateHit(ctx);
                ctx.getOrCreateTargetGroup(BuiltinTargetGroups.PROJECTILE.targetGroup).addTargets(Target.of(this));
                ctx.getOrCreateTargetGroup(BuiltinTargetGroups.ENTITY_HIT.targetGroup).addTargets(Target.of(entityHitResult.getEntity()));

                Vec3 clip = entityHitResult.getEntity().getBoundingBox().clip(position().subtract(getDeltaMovement()), position().add(getDeltaMovement())).orElse(entityHitResult.getEntity().getEyePosition());
                ctx.getOrCreateTargetGroup(BuiltinTargetGroups.HIT_POSITION.targetGroup).addTargets(Target.of(level(), clip));
            });

            discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult)
    {
        if(spell != null && !level().isClientSide())
        {
            spell.forceRun(level(), getPlayerOwner(), blockHitActivation, (ctx) ->
            {
                UnpackTagAction.unpackCapturedVariables(ctx, capturedVariables);
                activateHit(ctx);
                ctx.getOrCreateTargetGroup(BuiltinTargetGroups.PROJECTILE.targetGroup).addTargets(Target.of(this));
                ctx.getOrCreateTargetGroup(BuiltinTargetGroups.BLOCK_HIT.targetGroup).addTargets(Target.of(level(), blockHitResult.getBlockPos()));
                ctx.getOrCreateTargetGroup(BuiltinTargetGroups.HIT_POSITION.targetGroup).addTargets(Target.of(level(), blockHitResult.getLocation()));
            });

            discard();
        }
    }

    @Override
    public boolean shouldBurn()
    {
        return false;
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet)
    {
        super.recreateFromPacket(packet);

        // recreateFromPacket sets xRot/yRot but leaves xRotO/yRotO at 0 for one tick, so interpolated reads blend from 0
        this.xRotO = this.getXRot();
        this.yRotO = this.getYRot();
    }
    
    @Nullable
    public SpellInstance getSpell()
    {
        return spell;
    }

    public void setSpell(SpellInstance spell)
    {
        this.spell = spell;
    }

    public CompoundTag getCapturedVariables()
    {
        return capturedVariables;
    }

    public void setCapturedVariables(CompoundTag capturedVariables)
    {
        this.capturedVariables = capturedVariables;
    }

    public String getHitActivation()
    {
        return hitActivation;
    }

    public void setHitActivation(String hitActivation)
    {
        this.hitActivation = hitActivation;
    }

    private void activateHit(SpellContext ctx)
    {
        if(!hitActivation.isEmpty())
        {
            ctx.activate(hitActivation);
        }
    }

    @Nullable
    public Player getPlayerOwner()
    {
        if(getOwner() instanceof ServerPlayer player && !player.hasDisconnected())
        {
            return player;
        }
        else
        {
            return null;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt)
    {
        super.addAdditionalSaveData(nbt);

        if(spell != null)
        {
            if(spell.getNodeId() != null)
            {
                CompoundTag tag = new CompoundTag();
                spell.getNodeId().toNbt(tag);
                nbt.put("Spell", tag);
            }
            else
            {
                Registry<Spell> spellRegistry = Spells.getRegistry(level());
                nbt.putString("spellId", spell.getSpell().unwrap().map(ResourceKey::location, spellRegistry::getKey).toString());
            }
        }
        else
        {
            discard();
        }

        nbt.putInt("Timeout", timeout);
        nbt.putString("BlockHitActivation", blockHitActivation);
        nbt.putString("EntityHitActivation", entityHitActivation);
        nbt.putString("TimeoutActivation", timeoutActivation);
        nbt.put("CapturedVariables", capturedVariables);
        nbt.putString("HitActivation", hitActivation);
        nbt.putFloat("Gravity", getProjectileGravity());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt)
    {
        super.readAdditionalSaveData(nbt);

        if(nbt.contains("Spell", CompoundTag.TAG_COMPOUND))
        {
            FullSpellNodeId fullSpellNodeId = FullSpellNodeId.fromNbt(nbt.getCompound("Spell"));

            if(fullSpellNodeId != null)
            {
                spell = fullSpellNodeId.getSpellInstance(SpellTrees.getRegistry(level()));
            }
        }
        else if(nbt.contains("spellId", Tag.TAG_STRING))
        {
            Registry<Spell> spellRegistry = Spells.getRegistry(level());
            Holder<Spell> holder = spellRegistry.getHolder(ResourceKey.create(Spells.REGISTRY_KEY, ResourceLocation.parse(nbt.getString("spellId")))).orElse(null);

            if(holder != null)
            {
                spell = SpellInstance.direct(holder);
            }
        }

        if(spell == null)
        {
            discard();
            return;
        }

        timeout = nbt.getInt("Timeout");
        blockHitActivation = nbt.getString("BlockHitActivation");
        entityHitActivation = nbt.getString("EntityHitActivation");
        timeoutActivation = nbt.getString("TimeoutActivation");
        capturedVariables = nbt.getCompound("CapturedVariables");
        hitActivation = nbt.getString("HitActivation");
        setProjectileGravity(nbt.getFloat("Gravity"));
    }

    public static SpellProjectile shoot(Level level0, Vec3 position, Vec3 direction, @Nullable Entity source, SpellInstance spell, float velocity, float inaccuracy, int timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, ParticleOptions particle)
    {
        if(level0 instanceof ServerLevel level)
        {
            SpellProjectile projectile = new SpellProjectile(BuiltInRegisters.SPELL_PROJECTILE.get(), level, spell, timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle);
            projectile.setOwner(source);

            projectile.moveTo(position.x, position.y, position.z, 0F, 0F);
            projectile.shoot(direction.x, direction.y, direction.z, velocity, inaccuracy);

            projectile.lockRotationToVelocity();

            level.addFreshEntity(projectile);

            return projectile;
        }

        return null;
    }

    public static SpellProjectile shoot(Entity source, SpellInstance spell, float velocity, float inaccuracy, int timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, ParticleOptions particle)
    {
        return shoot(source.level(), source.getEyePosition(), source.getLookAngle().normalize(), source, spell, velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle);
    }
}
