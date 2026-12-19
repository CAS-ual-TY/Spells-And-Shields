package de.cas_ual_ty.spells.spell.action.target;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.DstTargetAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;

public class GetTargetGroupSizeAction extends DstTargetAction
{
    public static Codec<GetTargetGroupSizeAction> makeCodec(SpellActionType<GetTargetGroupSizeAction> type)
    {
        ActionCodecBuilder<GetTargetGroupSizeAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(dstCodec("source"));
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.varResult()), GetTargetGroupSizeAction::getResult);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var dst = values.get(field1);
            var result = values.get(field2);
            return new GetTargetGroupSizeAction(type, activation, dst, result);
        });
    }
    
    public static GetTargetGroupSizeAction make(Object activation, Object dst, String result)
    {
        return new GetTargetGroupSizeAction(SpellActionTypes.GET_TARGET_GROUP_SIZE.get(), activation.toString(), dst.toString(), result);
    }
    
    protected String result;
    
    public GetTargetGroupSizeAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetTargetGroupSizeAction(SpellActionType<?> type, String activation, String dst, String result)
    {
        super(type, activation, dst);
        this.result = result;
    }
    
    public String getResult()
    {
        return result;
    }
    
    @Override
    public void findTargets(SpellContext ctx, TargetGroup destination)
    {
        ctx.setCtxVar(CtxVarTypes.INT.get(), result, destination.size());
    }
}
