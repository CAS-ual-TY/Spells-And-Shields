package de.cas_ual_ty.spells.spell.action.target;

import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.action.variable.PackTagAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.projectile.HomingSpellProjectile;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import de.cas_ual_ty.spells.spell.target.Target;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

import java.util.List;
import java.util.Optional;

/**
 * Shoots one {@link HomingSpellProjectile} per target from a position: it leads its target (flies towards the
 * intercept point) and turns by at most {@code turn_rate} degrees per tick.
 */
public class HomeAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<HomeAction> makeCodec(SpellActionType<HomeAction> type)
    {
        ActionCodecBuilder<HomeAction> codecBuilder = new ActionCodecBuilder<>();
        var activation = codecBuilder.field(activationCodec());
        var source = codecBuilder.field(sourceCodec());
        var target = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.multiTarget()), HomeAction::getTarget);
        var velocity = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("velocity")), HomeAction::getVelocity);
        var turnRate = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("turn_rate"), CtxVarTypes.DOUBLE.get().immediate(15D), HomeAction::getTurnRate);
        var timeout = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("timeout")), HomeAction::getTimeout);
        var blockHitActivation = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("block_hit_activation"), "", HomeAction::getBlockHitActivation);
        var entityHitActivation = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("entity_hit_activation"), "", HomeAction::getEntityHitActivation);
        var timeoutActivation = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("timeout_activation"), "", HomeAction::getTimeoutActivation);
        var guidanceLostActivation = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("guidance_lost_activation"), "", HomeAction::getGuidanceLostActivation);
        var projectileDestination = codecBuilder.optionalField(Codec.STRING, ParamNames.destinationTarget("projectile"), "", HomeAction::getProjectileDestination);
        var particle = codecBuilder.field(ParticleTypes.CODEC.optionalFieldOf("particle"), HomeAction::getParticle);
        var capturedVariables = codecBuilder.optionalField(Codec.STRING.listOf(), "captured_variables", List.of(), HomeAction::getCapturedVariables);
        var hitActivation = codecBuilder.optionalField(Codec.STRING, ParamNames.asynchronousActivation("hit_activation"), "", HomeAction::getHitActivation);
        var shooter = codecBuilder.optionalField(Codec.STRING, ParamNames.singleTarget("shooter"), "", HomeAction::getShooter);
        return codecBuilder.build(values -> new HomeAction(type, values.get(activation), values.get(source), values.get(target), values.get(velocity), values.get(turnRate), values.get(timeout),
                values.get(blockHitActivation), values.get(entityHitActivation), values.get(timeoutActivation), values.get(guidanceLostActivation), values.get(projectileDestination),
                values.get(particle), values.get(capturedVariables), values.get(hitActivation)).withShooter(values.get(shooter)));
    }

    public static HomeAction make(Object activation, Object source, Object target, DynamicCtxVar<Double> velocity, DynamicCtxVar<Double> turnRate, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String guidanceLostActivation, String projectileDestination, ParticleOptions particle, List<String> capturedVariables, String hitActivation)
    {
        return new HomeAction(SpellActionTypes.HOME.get(), activation.toString(), source.toString(), target.toString(), velocity, turnRate, timeout, blockHitActivation, entityHitActivation, timeoutActivation, guidanceLostActivation, projectileDestination, Optional.ofNullable(particle), capturedVariables, hitActivation);
    }

    public static HomeAction make(Object activation, Object source, Object target, DynamicCtxVar<Double> velocity, DynamicCtxVar<Double> turnRate, DynamicCtxVar<Integer> timeout, String entityHitActivation, String projectileDestination)
    {
        return make(activation, source, target, velocity, turnRate, timeout, "", entityHitActivation, "", "", projectileDestination, null, List.of(), "");
    }

    protected String target;
    // credited for the projectile (kills, protection checks); empty: the source, if it is an entity
    protected String shooter = "";
    protected DynamicCtxVar<Double> velocity;
    protected DynamicCtxVar<Double> turnRate;
    protected DynamicCtxVar<Integer> timeout;

    protected String blockHitActivation;
    protected String entityHitActivation;
    protected String timeoutActivation;
    protected String guidanceLostActivation;
    protected String projectileDestination;

    protected Optional<ParticleOptions> particle;

    protected List<String> capturedVariables;
    protected String hitActivation;

    public HomeAction(SpellActionType<?> type)
    {
        super(type);
    }

    public HomeAction(SpellActionType<?> type, String activation, String source, String target, DynamicCtxVar<Double> velocity, DynamicCtxVar<Double> turnRate, DynamicCtxVar<Integer> timeout, String blockHitActivation, String entityHitActivation, String timeoutActivation, String guidanceLostActivation, String projectileDestination, Optional<ParticleOptions> particle, List<String> capturedVariables, String hitActivation)
    {
        super(type, activation, source);
        this.target = target;
        this.velocity = velocity;
        this.turnRate = turnRate;
        this.timeout = timeout;
        this.blockHitActivation = blockHitActivation;
        this.entityHitActivation = entityHitActivation;
        this.timeoutActivation = timeoutActivation;
        this.guidanceLostActivation = guidanceLostActivation;
        this.projectileDestination = projectileDestination;
        this.particle = particle;
        this.capturedVariables = capturedVariables;
        this.hitActivation = hitActivation;
    }

    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }

    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PositionTarget source)
    {
        velocity.getValue(ctx).ifPresent(velocity ->
        {
            turnRate.getValue(ctx).ifPresent(turnRate ->
            {
                timeout.getValue(ctx).ifPresent(timeout ->
                {
                    ctx.getTargetGroup(target).forEachTypeSafe(TargetTypes.ENTITY.get(), target ->
                    {
                        HomingSpellProjectile e = HomingSpellProjectile.home(ctx.level, source.getPosition(), target.getEntity(), ctx.spell, velocity.floatValue(), timeout, blockHitActivation, entityHitActivation, timeoutActivation, particle.orElse(null), turnRate.floatValue(), guidanceLostActivation);

                        if(e != null)
                        {
                            e.setCapturedVariables(PackTagAction.packCapturedVariables(ctx, capturedVariables));
                            e.setHitActivation(hitActivation);
                            ctx.getOrCreateTargetGroup(projectileDestination).addTargets(Target.of(e));
                            TargetTypes.ENTITY.get().ifType(source, entitySource -> e.setOwner(entitySource.getEntity()));
                            if(!shooter.isEmpty())
                            {
                                ctx.getTargetGroup(shooter).getSingleTarget().flatMap(t -> TargetTypes.ENTITY.get().ifType(t).map(EntityTarget::getEntity)).ifPresent(e::setOwner);
                            }
                        }
                    });
                });
            });
        });
    }

    public String getShooter()
    {
        return shooter;
    }

    public HomeAction withShooter(Object shooter)
    {
        this.shooter = shooter == null ? "" : shooter.toString();
        return this;
    }

    public String getTarget()
    {
        return target;
    }

    public DynamicCtxVar<Double> getVelocity()
    {
        return velocity;
    }

    public DynamicCtxVar<Double> getTurnRate()
    {
        return turnRate;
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

    public String getGuidanceLostActivation()
    {
        return guidanceLostActivation;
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
}
