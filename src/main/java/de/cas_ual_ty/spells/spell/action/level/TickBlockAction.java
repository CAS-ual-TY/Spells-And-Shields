package de.cas_ual_ty.spells.spell.action.level;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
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
import net.minecraft.core.BlockPos;

public class TickBlockAction extends AffectTypeAction<PositionTarget>
{
    public static Codec<TickBlockAction> makeCodec(SpellActionType<TickBlockAction> type)
    {
        ActionCodecBuilder<TickBlockAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("duration")), TickBlockAction::getDuration);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var duration = values.get(field2);
            return new TickBlockAction(type, activation, multiTargets, duration);
        });
    }
    
    public static TickBlockAction make(Object activation, Object multiTargets, DynamicCtxVar<Integer> duration)
    {
        return new TickBlockAction(SpellActionTypes.TICK_BLOCK.get(), activation.toString(), multiTargets.toString(), duration);
    }
    
    protected DynamicCtxVar<Integer> duration;
    
    public TickBlockAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public TickBlockAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Integer> duration)
    {
        super(type, activation, multiTargets);
        this.duration = duration;
    }
    
    public DynamicCtxVar<Integer> getDuration()
    {
        return duration;
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, PositionTarget positionTarget)
    {
        duration.getValue(ctx).ifPresent(duration ->
        {
            BlockPos pos = positionTarget.getBlockPos();
            ctx.level.scheduleTick(pos, ctx.level.getBlockState(pos).getBlock(), duration);
        });
    }
}
