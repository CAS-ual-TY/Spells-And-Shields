package de.cas_ual_ty.spells.spell.action.target;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.SrcDstTargetAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;

public class CopyTargetsAction extends SrcDstTargetAction
{
    public static Codec<CopyTargetsAction> makeCodec(SpellActionType<CopyTargetsAction> type)
    {
        ActionCodecBuilder<CopyTargetsAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(dstCodec());
        var field2 = codecBuilder.field(srcCodec());
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var dst = values.get(field1);
            var src = values.get(field2);
            return new CopyTargetsAction(type, activation, dst, src);
        });
    }
    
    public static CopyTargetsAction make(Object activation, Object dst, Object src)
    {
        return new CopyTargetsAction(SpellActionTypes.COPY_TARGETS.get(), activation.toString(), dst.toString(), src.toString());
    }
    
    public CopyTargetsAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public CopyTargetsAction(SpellActionType<?> type, String activation, String dst, String src)
    {
        super(type, activation, dst, src);
    }
    
    @Override
    public void findTargets(SpellContext ctx, TargetGroup source, TargetGroup destination)
    {
        destination.addTargets(source.getTargets());
    }
}
