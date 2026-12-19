package de.cas_ual_ty.spells.spell.action.fx;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.capability.ParticleEmitterHolder;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

public class ParticleEmitterAction extends AffectTypeAction<EntityTarget>
{
    public static Codec<ParticleEmitterAction> makeCodec(SpellActionType<ParticleEmitterAction> type)
    {
        ActionCodecBuilder<ParticleEmitterAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("duration")), ParticleEmitterAction::getDuration);
        var field3 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("delay")), ParticleEmitterAction::getDelay);
        var field4 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("amount")), ParticleEmitterAction::getAmount);
        var field5 = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("spread")), ParticleEmitterAction::getSpread);
        var field6 = codecBuilder.optionalField(CtxVarTypes.BOOLEAN.get().refCodec(), ParamNames.paramBoolean("motion_spread"), CtxVarTypes.BOOLEAN.get().immediate(true), ParticleEmitterAction::getMotionSpread);
        var field7 = codecBuilder.optionalField(CtxVarTypes.VEC3.get().refCodec(), ParamNames.paramVec3("offset"), CtxVarTypes.VEC3.get().immediate(Vec3.ZERO), ParticleEmitterAction::getOffset);
        var field8 = codecBuilder.field(ParticleTypes.CODEC.fieldOf("particle"), ParticleEmitterAction::getParticle);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var duration = values.get(field2);
            var delay = values.get(field3);
            var amount = values.get(field4);
            var spread = values.get(field5);
            var motionSpread = values.get(field6);
            var offset = values.get(field7);
            var particle = values.get(field8);
            return new ParticleEmitterAction(type, activation, multiTargets, duration, delay, amount, spread, motionSpread, offset, particle);
        });
    }
    
    public static ParticleEmitterAction make(Object activation, Object multiTargets, DynamicCtxVar<Integer> duration, DynamicCtxVar<Integer> delay, DynamicCtxVar<Integer> amount, DynamicCtxVar<Double> spread, DynamicCtxVar<Boolean> motionSpread, DynamicCtxVar<Vec3> offset, ParticleOptions particle)
    {
        return new ParticleEmitterAction(SpellActionTypes.PARTICLE_EMITTER.get(), activation.toString(), multiTargets.toString(), duration, delay, amount, spread, motionSpread, offset, particle);
    }
    
    protected DynamicCtxVar<Integer> duration;
    protected DynamicCtxVar<Integer> delay;
    protected DynamicCtxVar<Integer> amount;
    protected DynamicCtxVar<Double> spread;
    protected DynamicCtxVar<Boolean> motionSpread;
    protected DynamicCtxVar<Vec3> offset;
    protected ParticleOptions particle;
    
    public ParticleEmitterAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public ParticleEmitterAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Integer> duration, DynamicCtxVar<Integer> delay, DynamicCtxVar<Integer> amount, DynamicCtxVar<Double> spread, DynamicCtxVar<Boolean> motionSpread, DynamicCtxVar<Vec3> offset, ParticleOptions particle)
    {
        super(type, activation, multiTargets);
        this.duration = duration;
        this.delay = delay;
        this.amount = amount;
        this.spread = spread;
        this.offset = offset;
        this.motionSpread = motionSpread;
        this.particle = particle;
    }
    
    public DynamicCtxVar<Integer> getDuration()
    {
        return duration;
    }
    
    public DynamicCtxVar<Integer> getDelay()
    {
        return delay;
    }
    
    public DynamicCtxVar<Integer> getAmount()
    {
        return amount;
    }
    
    public DynamicCtxVar<Double> getSpread()
    {
        return spread;
    }
    
    public DynamicCtxVar<Boolean> getMotionSpread()
    {
        return motionSpread;
    }
    
    public DynamicCtxVar<Vec3> getOffset()
    {
        return offset;
    }
    
    public ParticleOptions getParticle()
    {
        return particle;
    }
    
    @Override
    public ITargetType<EntityTarget> getAffectedType()
    {
        return TargetTypes.ENTITY.get();
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, EntityTarget entityTarget)
    {
        duration.getValue(ctx).ifPresent(duration ->
        {
            delay.getValue(ctx).ifPresent(delay ->
            {
                amount.getValue(ctx).ifPresent(count ->
                {
                    spread.getValue(ctx).ifPresent(spread ->
                    {
                        motionSpread.getValue(ctx).ifPresent(motionSpread ->
                        {
                            offset.getValue(ctx).ifPresent(offset ->
                            {
                                ParticleEmitterHolder.getHolder(entityTarget.getEntity()).ifPresent(holder ->
                                {
                                    holder.addParticleEmitter(new ParticleEmitterHolder.ParticleEmitter(duration, delay, count, spread, motionSpread, offset, particle));
                                });
                            });
                        });
                    });
                });
            });
        });
    }
}
