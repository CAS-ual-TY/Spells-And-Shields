package de.cas_ual_ty.spells.spell.action.fx;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;

public class SpawnParticlesAction extends AffectTypeAction<PositionTarget>
{
    public static Codec<SpawnParticlesAction> makeCodec(SpellActionType<SpawnParticlesAction> type)
    {
        ActionCodecBuilder<SpawnParticlesAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(ParticleTypes.CODEC.fieldOf("particle"), SpawnParticlesAction::getParticle);
        var field3 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("count")), SpawnParticlesAction::getCount);
        var field4 = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("spread")), SpawnParticlesAction::getSpread);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var particle = values.get(field2);
            var count = values.get(field3);
            var spread = values.get(field4);
            return new SpawnParticlesAction(type, activation, multiTargets, particle, count, spread);
        });
    }
    
    public static SpawnParticlesAction make(Object activation, Object multiTargets, ParticleOptions particle, DynamicCtxVar<Integer> count, DynamicCtxVar<Double> spread)
    {
        return new SpawnParticlesAction(SpellActionTypes.SPAWN_PARTICLES.get(), activation.toString(), multiTargets.toString(), particle, count, spread);
    }
    
    protected ParticleOptions particle;
    protected DynamicCtxVar<Integer> count;
    protected DynamicCtxVar<Double> spread;
    
    public SpawnParticlesAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public SpawnParticlesAction(SpellActionType<?> type, String activation, String multiTargets, ParticleOptions particle, DynamicCtxVar<Integer> count, DynamicCtxVar<Double> spread)
    {
        super(type, activation, multiTargets);
        this.particle = particle;
        this.count = count;
        this.spread = spread;
    }
    
    public ParticleOptions getParticle()
    {
        return particle;
    }
    
    public DynamicCtxVar<Integer> getCount()
    {
        return count;
    }
    
    public DynamicCtxVar<Double> getSpread()
    {
        return spread;
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, PositionTarget positionTarget)
    {
        count.getValue(ctx).ifPresent(count ->
        {
            spread.getValue(ctx).ifPresent(spread ->
            {
                if(positionTarget.getLevel() instanceof ServerLevel level)
                {
                    level.sendParticles(
                            particle,
                            positionTarget.getPosition().x(),
                            positionTarget.getPosition().y(),
                            positionTarget.getPosition().z(),
                            count,
                            SpellsUtil.RANDOM.nextGaussian() * spread,
                            SpellsUtil.RANDOM.nextGaussian() * spread,
                            SpellsUtil.RANDOM.nextGaussian() * spread,
                            0
                    );
                }
            });
        });
    }
}
