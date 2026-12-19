package de.cas_ual_ty.spells.spell.action.control;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;

public class BranchAction extends SpellAction
{
    public static Codec<BranchAction> makeCodec(SpellActionType<BranchAction> type)
    {
        ActionCodecBuilder<BranchAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(Codec.STRING.fieldOf("label"), BranchAction::getLabel);
        var field2 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().refCodec().fieldOf(ParamNames.paramBoolean("conditional")), BranchAction::getConditional);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var label = values.get(field1);
            var conditional = values.get(field2);
            return new BranchAction(type, activation, label, conditional);
        });
    }
    
    public static BranchAction make(Object activation, String label, DynamicCtxVar<Boolean> conditional)
    {
        return new BranchAction(SpellActionTypes.BRANCH.get(), activation.toString(), label, conditional);
    }
    
    protected String label;
    protected DynamicCtxVar<Boolean> conditional;
    
    public BranchAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public BranchAction(SpellActionType<?> type, String activation, String label, DynamicCtxVar<Boolean> conditional)
    {
        super(type, activation);
        this.label = label;
        this.conditional = conditional;
    }
    
    public String getLabel()
    {
        return label;
    }
    
    public DynamicCtxVar<Boolean> getConditional()
    {
        return conditional;
    }
    
    @Override
    protected void wasActivated(SpellContext ctx)
    {
        if(conditional.getValue(ctx).orElse(false))
        {
            ctx.jumpToLabel(label);
        }
    }
}
