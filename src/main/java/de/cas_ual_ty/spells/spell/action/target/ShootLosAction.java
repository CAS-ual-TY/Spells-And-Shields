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
import de.cas_ual_ty.spells.spell.projectile.LosSpellProjectile;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.Target;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

import java.util.List;
import java.util.Optional;

/**
 * Like {@link ShootAction}, but the projectile is LOS (line of sight) guided by its shooter: it follows the shooter's line of
 * sight, see {@link LosSpellProjectile}.
 */
public class ShootLosAction extends AffectSingleTypeAction<EntityTarget>
{
    public static Codec<ShootLosAction> makeCodec(SpellActionType<ShootLosAction> type)
    {
        ActionCodecBuilder<ShootLosAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("velocity")), ShootLosAction::getVelocity);
        var field3 = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("turn_rate"), CtxVarTypes.DOUBLE.get().immediate(15D), ShootLosAction::getTurnRate);
        var field4 = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("max_range"), CtxVarTypes.DOUBLE.get().immediate(64D), ShootLosAction::getMaxRange);
        var field5 = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("max_angle"), CtxVarTypes.DOUBLE.get().immediate(180D), ShootLosAction::getMaxAngle);
        var field6 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("timeout")), ShootLosAction::getTimeout);
        var field7 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("block_hit_activation"), "", ShootLosAction::getBlockHitActivation);
        var field8 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("entity_hit_activation"), "", ShootLosAction::getEntityHitActivation);
        var field9 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("timeout_activation"), "", ShootLosAction::getTimeoutActivation);
        var field10 = codecBuilder.optionalField(Codec.STRING, ParamNames.destinationTarget("projectile"), "", ShootLosAction::getProjectileDestination);
        var field11 = codecBuilder.field(ParticleTypes.CODEC.optionalFieldOf("particle"), ShootLosAction::getParticle);
        var field12 = codecBuilder.optionalField(Codec.STRING.listOf(), "captured_variables", List.of(), ShootLosAction::getCapturedVariables);
        var field13 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("hit_activation"), "", ShootLosAction::getHitActivation);
        var field14 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("guidance_lost_activation"), "", ShootLosAction::getGuidanceLostActivation);
        var field15 = codecBuilder.optionalField(CtxVarTypes.BOOLEAN.get().refCodec(), ParamNames.paramBoolean("match_distance"), CtxVarTypes.BOOLEAN.get().immediate(false), ShootLosAction::getMatchDistance);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var velocity = values.get(field2);
            var turnRate = values.get(field3);
            var maxRange = values.get(field4);
            var maxAngle = values.get(field5);
            var timeout = values.get(field6);
            var blockHitActivation = values.get(field7);
            var entityHitActivation = values.get(field8);
            var timeoutActivation = values.get(field9);
            var projectileDestination = values.get(field10);
            var particle = values.get(field11);
            var capturedVariables = values.get(field12);
            var hitActivation = values.get(field13);
            var guidanceLostActivation = values.get(field14);
            var matchDistance = values.get(field15);
            ShootLosAction action = new ShootLosAction(type, activation, source, velocity, turnRate, maxRange, maxAngle, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, capturedVariables, hitActivation, guidanceLostActivation);
            action.matchDistance = matchDistance;
            return action;
        });
    }

    public static ShootLosAction make(Object activation, Object source, DynamicCtxVar<Double> velocity, DynamicCtxVar<Double> turnRate, DynamicCtxVar<Double> maxRange, DynamicCtxVar<Double> maxAngle, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle, List<String> capturedVariables, String hitActivation, String guidanceLostActivation)
    {
        return new ShootLosAction(SpellActionTypes.SHOOT_LOS.get(), activation.toString(), source.toString(), velocity, turnRate, maxRange, maxAngle, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, Optional.ofNullable(particle), capturedVariables, hitActivation, guidanceLostActivation);
    }

    public static ShootLosAction make(Object activation, Object source, DynamicCtxVar<Double> velocity, DynamicCtxVar<Double> turnRate, DynamicCtxVar<Double> maxRange, DynamicCtxVar<Double> maxAngle, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle, List<String> capturedVariables, String hitActivation, String guidanceLostActivation, DynamicCtxVar<Boolean> matchDistance)
    {
        ShootLosAction action = make(activation, source, velocity, turnRate, maxRange, maxAngle, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, capturedVariables, hitActivation, guidanceLostActivation);
        action.matchDistance = matchDistance;
        return action;
    }

    protected DynamicCtxVar<Double> velocity;
    protected DynamicCtxVar<Double> turnRate;
    protected DynamicCtxVar<Double> maxRange;
    protected DynamicCtxVar<Double> maxAngle;

    protected DynamicCtxVar<Integer> timeout;

    protected String blockHitActivation;
    protected String entityHitActivation;
    protected String timeoutActivation;
    protected String projectileDestination;

    protected Optional<ParticleOptions> particle;

    protected List<String> capturedVariables;
    protected String hitActivation;
    protected String guidanceLostActivation;
    protected DynamicCtxVar<Boolean> matchDistance = CtxVarTypes.BOOLEAN.get().immediate(false);

    public ShootLosAction(SpellActionType<?> type)
    {
        super(type);
    }

    public ShootLosAction(SpellActionType<?> type, String activation, String source, DynamicCtxVar<Double> velocity, DynamicCtxVar<Double> turnRate, DynamicCtxVar<Double> maxRange, DynamicCtxVar<Double> maxAngle, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, Optional<ParticleOptions> particle, List<String> capturedVariables, String hitActivation, String guidanceLostActivation)
    {
        super(type, activation, source);
        this.velocity = velocity;
        this.turnRate = turnRate;
        this.maxRange = maxRange;
        this.maxAngle = maxAngle;
        this.timeout = timeout;
        this.blockHitActivation = blockHitActivation;
        this.entityHitActivation = entityHitActivation;
        this.timeoutActivation = timeoutActivation;
        this.projectileDestination = projectileDestination;
        this.particle = particle;
        this.capturedVariables = capturedVariables;
        this.hitActivation = hitActivation;
        this.guidanceLostActivation = guidanceLostActivation;
    }

    public DynamicCtxVar<Double> getVelocity()
    {
        return velocity;
    }

    public DynamicCtxVar<Double> getTurnRate()
    {
        return turnRate;
    }

    public DynamicCtxVar<Double> getMaxRange()
    {
        return maxRange;
    }

    public DynamicCtxVar<Double> getMaxAngle()
    {
        return maxAngle;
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

    public String getGuidanceLostActivation()
    {
        return guidanceLostActivation;
    }

    public DynamicCtxVar<Boolean> getMatchDistance()
    {
        return matchDistance;
    }

    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, EntityTarget entityTarget)
    {
        velocity.getValue(ctx).ifPresent(velocity ->
        {
            turnRate.getValue(ctx).ifPresent(turnRate ->
            {
                maxRange.getValue(ctx).ifPresent(maxRange ->
                {
                    maxAngle.getValue(ctx).ifPresent(maxAngle ->
                    {
                        timeout.getValue(ctx).ifPresent(timeout ->
                        {
                            LosSpellProjectile e = LosSpellProjectile.shoot(entityTarget.getEntity(), ctx.spell, velocity.floatValue(), timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle.orElse(null), turnRate.floatValue(), maxRange, maxAngle, guidanceLostActivation);
                            if(e != null)
                            {
                                e.setCapturedVariables(PackTagAction.packCapturedVariables(ctx, capturedVariables));
                                e.setHitActivation(hitActivation);
                                e.setMatchDistance(matchDistance.getValue(ctx).orElse(false));
                                ctx.getOrCreateTargetGroup(projectileDestination).addTargets(Target.of(e));
                            }
                        });
                    });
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
