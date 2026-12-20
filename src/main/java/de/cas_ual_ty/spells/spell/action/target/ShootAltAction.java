package de.cas_ual_ty.spells.spell.action.target;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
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
        ActionCodecBuilder<ShootAltAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(CtxVarTypes.VEC3.get().refCodec().fieldOf(ParamNames.paramVec3("velocity")), ShootAltAction::getVelocity);
        var field3 = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("inaccuracy"), CtxVarTypes.DOUBLE.get().immediate(0D), ShootAltAction::getInaccuracy);
        var field4 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("timeout")), ShootAltAction::getTimeout);
        var field5 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("block_hit_activation"), "", ShootAltAction::getBlockHitActivation);
        var field6 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("entity_hit_activation"), "", ShootAltAction::getEntityHitActivation);
        var field7 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("timeout_activation"), "", ShootAltAction::getTimeoutActivation);
        var field8 = codecBuilder.optionalField(Codec.STRING, ParamNames.destinationTarget("projectile"), "", ShootAltAction::getProjectileDestination);
        var field9 = codecBuilder.field(ParticleTypes.CODEC.optionalFieldOf("particle"), ShootAltAction::getParticle);
        var field10 = codecBuilder.field(Codec.STRING.optionalFieldOf(ParamNames.singleTarget("shooter")).xmap(o -> o.orElse(""), s -> s.isEmpty() ? Optional.empty() : Optional.of(s)), ShootAltAction::getShooter, ParamNames.singleTarget("shooter"), Codec.STRING, "");
        var field11 = codecBuilder.optionalField(Codec.STRING.listOf(), "captured_variables", List.of(), ShootAltAction::getCapturedVariables);
        var field12 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("hit_activation"), "", ShootAltAction::getHitActivation);
        var field13 = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("gravity"), CtxVarTypes.DOUBLE.get().immediate(0D), ShootAltAction::getGravity);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var velocity = values.get(field2);
            var inaccuracy = values.get(field3);
            var timeout = values.get(field4);
            var blockHitActivation = values.get(field5);
            var entityHitActivation = values.get(field6);
            var timeoutActivation = values.get(field7);
            var projectileDestination = values.get(field8);
            var particle = values.get(field9);
            var shooter = values.get(field10);
            var capturedVariables = values.get(field11);
            var hitActivation = values.get(field12);
            ShootAltAction action = new ShootAltAction(type, activation, source, velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, shooter, capturedVariables, hitActivation);
            action.gravity = values.get(field13);
            return action;
        });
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
    // blocks/tick² pulled down every tick, 0 = flies straight (arrows: 0.05)
    protected DynamicCtxVar<Double> gravity = CtxVarTypes.DOUBLE.get().immediate(0D);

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

    public DynamicCtxVar<Double> getGravity()
    {
        return gravity;
    }

    public ShootAltAction withGravity(DynamicCtxVar<Double> gravity)
    {
        this.gravity = gravity;
        return this;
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
                    SpellProjectile e = SpellProjectile.shoot(ctx.level, positionTarget.getPosition(), velocity, shooter, ctx.spell, (float) velocity.length(), inaccuracy.floatValue(), timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle.orElse(null));
                    if(e != null)
                    {
                        e.setCapturedVariables(PackTagAction.packCapturedVariables(ctx, capturedVariables));
                        e.setHitActivation(hitActivation);
                        e.setProjectileGravity(gravity.getValue(ctx).orElse(0D).floatValue());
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
