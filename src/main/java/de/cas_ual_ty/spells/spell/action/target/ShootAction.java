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
import de.cas_ual_ty.spells.spell.target.Target;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

import java.util.List;
import java.util.Optional;

public class ShootAction extends AffectSingleTypeAction<EntityTarget>
{
    public static Codec<ShootAction> makeCodec(SpellActionType<ShootAction> type)
    {
        ActionCodecBuilder<ShootAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("velocity")), ShootAction::getVelocity);
        var field3 = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("inaccuracy"), CtxVarTypes.DOUBLE.get().immediate(0D), ShootAction::getInaccuracy);
        var field4 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("timeout")), ShootAction::getTimeout);
        var field5 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("block_hit_activation"), "", ShootAction::getBlockHitActivation);
        var field6 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("entity_hit_activation"), "", ShootAction::getEntityHitActivation);
        var field7 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("timeout_activation"), "", ShootAction::getTimeoutActivation);
        var field8 = codecBuilder.optionalField(Codec.STRING, ParamNames.destinationTarget("projectile"), "", ShootAction::getProjectileDestination);
        var field9 = codecBuilder.field(ParticleTypes.CODEC.optionalFieldOf("particle"), ShootAction::getParticle);
        var field10 = codecBuilder.optionalField(Codec.STRING.listOf(), "captured_variables", List.of(), ShootAction::getCapturedVariables);
        var field11 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("hit_activation"), "", ShootAction::getHitActivation);
        var field12 = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("gravity"), CtxVarTypes.DOUBLE.get().immediate(0D), ShootAction::getGravity);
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
            var capturedVariables = values.get(field10);
            var hitActivation = values.get(field11);
            ShootAction action = new ShootAction(type, activation, source, velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, capturedVariables, hitActivation);
            action.gravity = values.get(field12);
            return action;
        });
    }

    public static ShootAction make(Object activation, Object source, DynamicCtxVar<Double> velocity, DynamicCtxVar<Double> inaccuracy, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle, List<String> capturedVariables, String hitActivation)
    {
        return new ShootAction(SpellActionTypes.SHOOT.get(), activation.toString(), source.toString(), velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, Optional.ofNullable(particle), capturedVariables, hitActivation);
    }

    public static ShootAction make(Object activation, Object source, DynamicCtxVar<Double> velocity, DynamicCtxVar<Double> inaccuracy, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle, List<String> capturedVariables)
    {
        return make(activation, source, velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, capturedVariables, "");
    }

    public static ShootAction make(Object activation, Object source, DynamicCtxVar<Double> velocity, DynamicCtxVar<Double> inaccuracy, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle)
    {
        return make(activation, source, velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, List.of());
    }

    public static ShootAction make(Object activation, Object source, DynamicCtxVar<Double> velocity, DynamicCtxVar<Double> inaccuracy, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination)
    {
        return make(activation, source, velocity, inaccuracy, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, null);
    }

    protected DynamicCtxVar<Double> velocity;
    protected DynamicCtxVar<Double> inaccuracy;

    protected DynamicCtxVar<Integer> timeout;

    protected String blockHitActivation;
    protected String entityHitActivation;
    protected String timeoutActivation;
    protected String projectileDestination;

    protected Optional<ParticleOptions> particle;

    protected List<String> capturedVariables;
    protected String hitActivation;
    // blocks/tick² pulled down every tick, 0 = flies straight (arrows: 0.05)
    protected DynamicCtxVar<Double> gravity = CtxVarTypes.DOUBLE.get().immediate(0D);

    public ShootAction(SpellActionType<?> type)
    {
        super(type);
    }

    public ShootAction(SpellActionType<?> type, String activation, String source, DynamicCtxVar<Double> velocity, DynamicCtxVar<Double> inaccuracy, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, Optional<ParticleOptions> particle, List<String> capturedVariables, String hitActivation)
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
        this.capturedVariables = capturedVariables;
        this.hitActivation = hitActivation;
    }

    public DynamicCtxVar<Double> getVelocity()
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

    public List<String> getCapturedVariables()
    {
        return capturedVariables;
    }

    public DynamicCtxVar<Double> getGravity()
    {
        return gravity;
    }

    public ShootAction withGravity(DynamicCtxVar<Double> gravity)
    {
        this.gravity = gravity;
        return this;
    }

    public String getHitActivation()
    {
        return hitActivation;
    }

    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, EntityTarget entityTarget)
    {
        velocity.getValue(ctx).ifPresent(velocity ->
        {
            inaccuracy.getValue(ctx).ifPresent(inaccuracy ->
            {
                timeout.getValue(ctx).ifPresent(timeout ->
                {
                    SpellProjectile e = SpellProjectile.shoot(entityTarget.getEntity(), ctx.spell, velocity.floatValue(), inaccuracy.floatValue(), timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle.orElse(null));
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
    public ITargetType<EntityTarget> getAffectedType()
    {
        return TargetTypes.ENTITY.get();
    }
}
