package de.cas_ual_ty.spells.spell.action.base;

import de.cas_ual_ty.spells.spell.action.ActionField;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;

public abstract class SrcDstTargetAction extends DstTargetAction
{
    public static <T extends SrcDstTargetAction> ActionField<T, String> srcCodec()
    {
        return ActionField.of(Codec.STRING.fieldOf(ParamNames.multiTarget("source")), SrcDstTargetAction::getSrc);
    }
    
    protected String src;
    
    public SrcDstTargetAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public SrcDstTargetAction(SpellActionType<?> type, String activation, String dst, String src)
    {
        super(type, activation, dst);
        this.src = src;
    }
    
    public String getSrc()
    {
        return src;
    }
    
    @Override
    public void findTargets(SpellContext ctx, TargetGroup destination)
    {
        TargetGroup source = ctx.getTargetGroup(src);
        
        if(source != null)
        {
            findTargets(ctx, source, destination);
        }
    }
    
    public abstract void findTargets(SpellContext ctx, TargetGroup source, TargetGroup destination);
}
