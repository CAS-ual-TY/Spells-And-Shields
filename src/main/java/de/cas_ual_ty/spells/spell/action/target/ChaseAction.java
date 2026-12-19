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
import de.cas_ual_ty.spells.spell.projectile.ChasingSpellProjectile;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import de.cas_ual_ty.spells.spell.target.Target;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

import java.util.List;
import java.util.Optional;

public class ChaseAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<ChaseAction> makeCodec(SpellActionType<ChaseAction> type)
    {
        ActionCodecBuilder<ChaseAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.multiTarget()), ChaseAction::getTarget);
        var field3 = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("velocity")), ChaseAction::getVelocity);
        var field4 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("timeout")), ChaseAction::getTimeout);
        var field5 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("block_hit_activation"), "", ChaseAction::getBlockHitActivation);
        var field6 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("entity_hit_activation"), "", ChaseAction::getEntityHitActivation);
        var field7 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("timeout_activation"), "", ChaseAction::getTimeoutActivation);
        var field8 = codecBuilder.optionalField(Codec.STRING, ParamNames.destinationTarget("projectile"), "", ChaseAction::getProjectileDestination);
        var field9 = codecBuilder.field(ParticleTypes.CODEC.optionalFieldOf("particle"), ChaseAction::getParticle);
        var field10 = codecBuilder.optionalField(Codec.STRING.listOf(), "captured_variables", List.of(), ChaseAction::getCapturedVariables);
        var field11 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("hit_activation"), "", ChaseAction::getHitActivation);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var target = values.get(field2);
            var velocity = values.get(field3);
            var timeout = values.get(field4);
            var blockHitActivation = values.get(field5);
            var entityHitActivation = values.get(field6);
            var timeoutActivation = values.get(field7);
            var projectileDestination = values.get(field8);
            var particle = values.get(field9);
            var capturedVariables = values.get(field10);
            var hitActivation = values.get(field11);
            return new ChaseAction(type, activation, source, target, velocity, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, capturedVariables, hitActivation);
        });
    }

    public static ChaseAction make(Object activation, Object source, Object target, DynamicCtxVar<Double> velocity, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle, List<String> capturedVariables, String hitActivation)
    {
        return new ChaseAction(SpellActionTypes.CHASE.get(), activation.toString(), source.toString(), target.toString(), velocity, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, Optional.ofNullable(particle), capturedVariables, hitActivation);
    }

    public static ChaseAction make(Object activation, Object source, Object target, DynamicCtxVar<Double> velocity, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle, List<String> capturedVariables)
    {
        return make(activation, source, target, velocity, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, capturedVariables, "");
    }

    public static ChaseAction make(Object activation, Object source, Object target, DynamicCtxVar<Double> velocity, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle)
    {
        return make(activation, source, target, velocity, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, List.of());
    }

    public static ChaseAction make(Object activation, Object source, Object target, DynamicCtxVar<Double> velocity, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination)
    {
        return make(activation, source, target, velocity, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, null);
    }

    protected String target;
    protected DynamicCtxVar<Double> velocity;

    protected DynamicCtxVar<Integer> timeout;

    protected String blockHitActivation;
    protected String entityHitActivation;
    protected String timeoutActivation;
    protected String projectileDestination;

    protected Optional<ParticleOptions> particle;

    protected List<String> capturedVariables;
    protected String hitActivation;

    public ChaseAction(SpellActionType<?> type)
    {
        super(type);
    }

    public ChaseAction(SpellActionType<?> type, String activation, String source, String target, DynamicCtxVar<Double> velocity, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, Optional<ParticleOptions> particle, List<String> capturedVariables, String hitActivation)
    {
        super(type, activation, source);
        this.target = target;
        this.velocity = velocity;
        this.timeout = timeout;
        this.blockHitActivation = blockHitActivation;
        this.entityHitActivation = entityHitActivation;
        this.timeoutActivation = timeoutActivation;
        this.projectileDestination = projectileDestination;
        this.particle = particle;
        this.capturedVariables = capturedVariables;
        this.hitActivation = hitActivation;
    }

    public String getTarget()
    {
        return target;
    }

    public DynamicCtxVar<Double> getVelocity()
    {
        return velocity;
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

    public String getHitActivation()
    {
        return hitActivation;
    }

    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PositionTarget source1)
    {
        velocity.getValue(ctx).ifPresent(velocity ->
        {
            timeout.getValue(ctx).ifPresent(timeout ->
            {
                ctx.getTargetGroup(target).forEachTypeSafe(TargetTypes.ENTITY.get(), target ->
                {
                    ChasingSpellProjectile e = ChasingSpellProjectile.chase(ctx.level, source1.getPosition(), null, target.getEntity(), ctx.spell, velocity.floatValue(), timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle.orElse(null));
                    if(e != null)
                    {
                        e.setCapturedVariables(PackTagAction.packCapturedVariables(ctx, capturedVariables));
                        e.setHitActivation(hitActivation);
                        ctx.getOrCreateTargetGroup(projectileDestination).addTargets(Target.of(e));
                        TargetTypes.ENTITY.get().ifType(source1, source ->
                        {
                            e.setOwner(source.getEntity());
                        });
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
