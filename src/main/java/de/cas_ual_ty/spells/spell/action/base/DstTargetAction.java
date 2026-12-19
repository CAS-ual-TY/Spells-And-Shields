package de.cas_ual_ty.spells.spell.action.base;

import de.cas_ual_ty.spells.spell.action.ActionField;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;

public abstract class DstTargetAction extends SpellAction
{
    public static <T extends DstTargetAction> ActionField<T, String> dstCodec()
    {
        return dstCodec("destination");
    }
    
    /** Like {@link #dstCodec()}, but optional: left out = "" (don't store). */
    public static <T extends DstTargetAction> ActionField<T, String> optionalDstCodec()
    {
        return ActionField.optional(Codec.STRING, ParamNames.destinationTarget("destination"), "", DstTargetAction::getDst);
    }
    
    public static <T extends DstTargetAction> ActionField<T, String> dstCodec(String key)
    {
        return ActionField.of(Codec.STRING.fieldOf(ParamNames.destinationTarget(key)), DstTargetAction::getDst);
    }
    
    protected String dst;
    
    public DstTargetAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public DstTargetAction(SpellActionType<?> type, String activation, String dst)
    {
        super(type, activation);
        this.dst = dst;
    }
    
    public String getDst()
    {
        return dst;
    }
    
    @Override
    public void wasActivated(SpellContext ctx)
    {
        findTargets(ctx, ctx.getOrCreateTargetGroup(dst));
    }
    
    public abstract void findTargets(SpellContext ctx, TargetGroup destination);
}
