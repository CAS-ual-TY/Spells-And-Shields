package de.cas_ual_ty.spells.spell.action.target;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.DstTargetAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;

public class ClearTargetsAction extends DstTargetAction
{
    public static Codec<ClearTargetsAction> makeCodec(SpellActionType<ClearTargetsAction> type)
    {
        ActionCodecBuilder<ClearTargetsAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(dstCodec());
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var dst = values.get(field1);
            return new ClearTargetsAction(type, activation, dst);
        });
    }
    
    public static ClearTargetsAction make(Object activation, Object dst)
    {
        return new ClearTargetsAction(SpellActionTypes.CLEAR_TARGETS.get(), activation.toString(), dst.toString());
    }
    
    public ClearTargetsAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public ClearTargetsAction(SpellActionType<?> type, String activation, String dst)
    {
        super(type, activation, dst);
    }
    
    @Override
    public void findTargets(SpellContext ctx, TargetGroup destination)
    {
        destination.clear();
    }
}
