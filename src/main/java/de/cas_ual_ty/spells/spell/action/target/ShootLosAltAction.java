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
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import de.cas_ual_ty.spells.spell.target.Target;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * Like {@link ShootAltAction} (any position, given velocity), but the projectile is LOS (line of sight) guided by {@code guide}: it
 * follows the guide's line of sight, see {@link LosSpellProjectile}. The guide is also credited as the shooter.
 */
public class ShootLosAltAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<ShootLosAltAction> makeCodec(SpellActionType<ShootLosAltAction> type)
    {
        ActionCodecBuilder<ShootLosAltAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(CtxVarTypes.VEC3.get().refCodec().fieldOf(ParamNames.paramVec3("velocity")), ShootLosAltAction::getVelocity);
        var field3 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.singleTarget("guide")), ShootLosAltAction::getGuide);
        var field4 = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("turn_rate"), CtxVarTypes.DOUBLE.get().immediate(15D), ShootLosAltAction::getTurnRate);
        var field5 = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("max_range"), CtxVarTypes.DOUBLE.get().immediate(64D), ShootLosAltAction::getMaxRange);
        var field6 = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("max_angle"), CtxVarTypes.DOUBLE.get().immediate(180D), ShootLosAltAction::getMaxAngle);
        var field7 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("timeout")), ShootLosAltAction::getTimeout);
        var field8 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("block_hit_activation"), "", ShootLosAltAction::getBlockHitActivation);
        var field9 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("entity_hit_activation"), "", ShootLosAltAction::getEntityHitActivation);
        var field10 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("timeout_activation"), "", ShootLosAltAction::getTimeoutActivation);
        var field11 = codecBuilder.optionalField(Codec.STRING, ParamNames.destinationTarget("projectile"), "", ShootLosAltAction::getProjectileDestination);
        var field12 = codecBuilder.field(ParticleTypes.CODEC.optionalFieldOf("particle"), ShootLosAltAction::getParticle);
        var field13 = codecBuilder.optionalField(Codec.STRING.listOf(), "captured_variables", List.of(), ShootLosAltAction::getCapturedVariables);
        var field14 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("hit_activation"), "", ShootLosAltAction::getHitActivation);
        var field15 = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("guidance_lost_activation"), "", ShootLosAltAction::getGuidanceLostActivation);
        var field16 = codecBuilder.optionalField(CtxVarTypes.BOOLEAN.get().refCodec(), ParamNames.paramBoolean("match_distance"), CtxVarTypes.BOOLEAN.get().immediate(false), ShootLosAltAction::getMatchDistance);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var velocity = values.get(field2);
            var guide = values.get(field3);
            var turnRate = values.get(field4);
            var maxRange = values.get(field5);
            var maxAngle = values.get(field6);
            var timeout = values.get(field7);
            var blockHitActivation = values.get(field8);
            var entityHitActivation = values.get(field9);
            var timeoutActivation = values.get(field10);
            var projectileDestination = values.get(field11);
            var particle = values.get(field12);
            var capturedVariables = values.get(field13);
            var hitActivation = values.get(field14);
            var guidanceLostActivation = values.get(field15);
            var matchDistance = values.get(field16);
            ShootLosAltAction action = new ShootLosAltAction(type, activation, source, velocity, guide, turnRate, maxRange, maxAngle, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, capturedVariables, hitActivation, guidanceLostActivation);
            action.matchDistance = matchDistance;
            return action;
        });
    }

    public static ShootLosAltAction make(Object activation, Object source, DynamicCtxVar<Vec3> velocity, Object guide, DynamicCtxVar<Double> turnRate, DynamicCtxVar<Double> maxRange, DynamicCtxVar<Double> maxAngle, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle, List<String> capturedVariables, String hitActivation, String guidanceLostActivation)
    {
        return new ShootLosAltAction(SpellActionTypes.SHOOT_LOS_ALT.get(), activation.toString(), source.toString(), velocity, guide.toString(), turnRate, maxRange, maxAngle, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, Optional.ofNullable(particle), capturedVariables, hitActivation, guidanceLostActivation);
    }

    public static ShootLosAltAction make(Object activation, Object source, DynamicCtxVar<Vec3> velocity, Object guide, DynamicCtxVar<Double> turnRate, DynamicCtxVar<Double> maxRange, DynamicCtxVar<Double> maxAngle, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, ParticleOptions particle, List<String> capturedVariables, String hitActivation, String guidanceLostActivation, DynamicCtxVar<Boolean> matchDistance)
    {
        ShootLosAltAction action = make(activation, source, velocity, guide, turnRate, maxRange, maxAngle, timeout, blockHitActivation, entityHitActivation, timeoutActivation, projectileDestination, particle, capturedVariables, hitActivation, guidanceLostActivation);
        action.matchDistance = matchDistance;
        return action;
    }

    protected DynamicCtxVar<Vec3> velocity;
    protected String guide;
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

    public ShootLosAltAction(SpellActionType<?> type)
    {
        super(type);
    }

    public ShootLosAltAction(SpellActionType<?> type, String activation, String source, DynamicCtxVar<Vec3> velocity, String guide, DynamicCtxVar<Double> turnRate, DynamicCtxVar<Double> maxRange, DynamicCtxVar<Double> maxAngle, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String projectileDestination, Optional<ParticleOptions> particle, List<String> capturedVariables, String hitActivation, String guidanceLostActivation)
    {
        super(type, activation, source);
        this.velocity = velocity;
        this.guide = guide;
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

    public DynamicCtxVar<Vec3> getVelocity()
    {
        return velocity;
    }

    public String getGuide()
    {
        return guide;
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
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PositionTarget positionTarget)
    {
        Entity guide = ctx.getTargetGroup(this.guide).getSingleTarget().flatMap(t -> TargetTypes.ENTITY.get().ifType(t).map(EntityTarget::getEntity)).orElse(null);

        if(guide == null)
        {
            return;
        }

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
                            LosSpellProjectile e = LosSpellProjectile.shoot(ctx.level, positionTarget.getPosition(), velocity, guide, ctx.spell, (float) velocity.length(), timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle.orElse(null), turnRate.floatValue(), maxRange, maxAngle, guidanceLostActivation);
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
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
}
