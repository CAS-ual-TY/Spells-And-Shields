package de.cas_ual_ty.spells.spell.action.target;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.action.variable.PackTagAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.projectile.SpellProjectile;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import de.cas_ual_ty.spells.spell.target.Target;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

public class ShootAltAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<ShootAltAction> makeCodec(SpellActionType<ShootAltAction> type)
    {
        return RecordCodecBuilder.create(instance -> instance.group(
                activationCodec(),
                sourceCodec(),
                CtxVarTypes.VEC3.get().refCodec().fieldOf(ParamNames.paramDouble("velocity")).forGetter(ShootAltAction::getVelocity),
                CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("inaccuracy")).forGetter(ShootAltAction::getInaccuracy),
                CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("timeout")).forGetter(ShootAltAction::getTimeout),
                Codec.STRING.fieldOf(ParamNames.asynchronousActivation("block_hit_activation")).forGetter(ShootAltAction::getBlockHitActivation),
                Codec.STRING.fieldOf(ParamNames.asynchronousActivation("entity_hit_activation")).forGetter(ShootAltAction::getEntityHitActivation),
                Codec.STRING.fieldOf(ParamNames.asynchronousActivation("timeout_activation")).forGetter(ShootAltAction::getTimeoutActivation),
                Codec.STRING.fieldOf(ParamNames.destinationTarget("projectile")).forGetter(ShootAltAction::getProjectileDestination),
                ParticleTypes.CODEC.optionalFieldOf("particle").forGetter(ShootAltAction::getParticle),
                Codec.STRING.optionalFieldOf(ParamNames.singleTarget("shooter")).xmap(o -> o.orElse(""), s -> s.isEmpty() ? Optional.empty() : Optional.of(s)).forGetter(ShootAltAction::getShooter),
                Codec.STRING.listOf().optionalFieldOf("captured_variables", List.of()).forGetter(ShootAltAction::getCapturedVariables),
                Codec.STRING.optionalFieldOf(ParamNames.asynchronousActivation("hit_activation"), "").forGetter(ShootAltAction::getHitActivation)
        ).apply(instance, (activation, source, velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, shooter, capturedVariables, hitActivation) -> new ShootAltAction(type, activation, source, velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, shooter, capturedVariables, hitActivation)));
    }

    public static ShootAltAction make(Object activation, Object source, DynamicCtxVar<Vec3> velocity, DynamicCtxVar<Double> inaccuracy, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle, @Nullable Object shooter, List<String> capturedVariables, String hitActivation)
    {
        return new ShootAltAction(SpellActionTypes.SHOOT_ALT.get(), activation.toString(), source.toString(), velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, Optional.ofNullable(particle), shooter == null ? "" : shooter.toString(), capturedVariables, hitActivation);
    }

    public static ShootAltAction make(Object activation, Object source, DynamicCtxVar<Vec3> velocity, DynamicCtxVar<Double> inaccuracy, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle, @Nullable Object shooter, List<String> capturedVariables)
    {
        return make(activation, source, velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, shooter, capturedVariables, "");
    }

    public static ShootAltAction make(Object activation, Object source, DynamicCtxVar<Vec3> velocity, DynamicCtxVar<Double> inaccuracy, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle, @Nullable Object shooter)
    {
        return make(activation, source, velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, shooter, List.of());
    }

    public static ShootAltAction make(Object activation, Object source, DynamicCtxVar<Vec3> velocity, DynamicCtxVar<Double> inaccuracy, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, @Nullable Object shooter)
    {
        return make(activation, source, velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, null, shooter);
    }

    protected DynamicCtxVar<Vec3> velocity;
    protected DynamicCtxVar<Double> inaccuracy;

    protected DynamicCtxVar<Integer> timeout;

    protected String blockHitActivation;
    protected String entityHitActivation;
    protected String timeoutActivation;
    protected String projectileDestination;

    protected Optional<ParticleOptions> particle;

    protected String shooter;

    protected List<String> capturedVariables;
    protected String hitActivation;

    public ShootAltAction(SpellActionType<?> type)
    {
        super(type);
    }

    public ShootAltAction(SpellActionType<?> type, String activation, String source, DynamicCtxVar<Vec3> velocity, DynamicCtxVar<Double> inaccuracy, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, Optional<ParticleOptions> particle, String shooter, List<String> capturedVariables, String hitActivation)
    {
        super(type, activation, source);
        this.velocity = velocity;
        this.inaccuracy = inaccuracy;
        this.timeout = timeout;
        this.blockHitActivation = blockHitActivation;
        this.entityHitActivation = entityHitActivation;
        this.timeoutActivation = timeoutActivation;
        this.projectileDestination = projectileDestination;
        this.particle = particle;
        this.shooter = shooter;
        this.capturedVariables = capturedVariables;
        this.hitActivation = hitActivation;
    }

    public DynamicCtxVar<Vec3> getVelocity()
    {
        return velocity;
    }

    public DynamicCtxVar<Double> getInaccuracy()
    {
        return inaccuracy;
    }

    public DynamicCtxVar<Integer> getTimeout()
    {
        return timeout;
    }

    public String getBlockHitActivation()
    {
        return blockHitActivation;
    }

    public String getEntityHitActivation()
    {
        return entityHitActivation;
    }

    public String getTimeoutActivation()
    {
        return timeoutActivation;
    }

    public String getProjectileDestination()
    {
        return projectileDestination;
    }

    public Optional<ParticleOptions> getParticle()
    {
        return particle;
    }

    public String getShooter()
    {
        return shooter;
    }

    public List<String> getCapturedVariables()
    {
        return capturedVariables;
    }

    public String getHitActivation()
    {
        return hitActivation;
    }

    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PositionTarget positionTarget)
    {
        velocity.getValue(ctx).ifPresent(velocity ->
        {
            inaccuracy.getValue(ctx).ifPresent(inaccuracy ->
            {
                timeout.getValue(ctx).ifPresent(timeout ->
                {
                    Entity shooter = ctx.getTargetGroup(this.shooter).getSingleTarget().flatMap(t -> TargetTypes.ENTITY.get().ifType(t).map(EntityTarget::getEntity)).orElse(null);
                    SpellProjectile e = SpellProjectile.shoot(ctx.level, positionTarget.getPosition(), velocity, shooter, ctx.spell, inaccuracy.floatValue(), (float) velocity.length(), timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle.orElse(null));
                    if(e != null)
                    {
                        e.setCapturedVariables(PackTagAction.packCapturedVariables(ctx, capturedVariables));
                        e.setHitActivation(hitActivation);
                        ctx.getOrCreateTargetGroup(projectileDestination).addTargets(Target.of(e));
                    }
                });
            });
        });
    }

    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
}
