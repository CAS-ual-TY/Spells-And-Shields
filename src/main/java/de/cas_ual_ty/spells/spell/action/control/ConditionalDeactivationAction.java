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

public class ConditionalDeactivationAction extends SpellAction
{
    public static Codec<ConditionalDeactivationAction> makeCodec(SpellActionType<ConditionalDeactivationAction> type)
    {
        ActionCodecBuilder<ConditionalDeactivationAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().refCodec().fieldOf(ParamNames.paramBoolean("condition")), ConditionalDeactivationAction::getCondition);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var condition = values.get(field1);
            return new ConditionalDeactivationAction(type, activation, condition);
        });
    }
    
    public static ConditionalDeactivationAction make(Object activation, DynamicCtxVar<Boolean> condition)
    {
        return new ConditionalDeactivationAction(SpellActionTypes.CONDITIONAL_DEACTIVATION.get(), activation.toString(), condition);
    }
    
    protected DynamicCtxVar<Boolean> condition;
    
    public ConditionalDeactivationAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public ConditionalDeactivationAction(SpellActionType<?> type, String activation, DynamicCtxVar<Boolean> condition)
    {
        super(type, activation);
        this.condition = condition;
    }
    
    public DynamicCtxVar<Boolean> getCondition()
    {
        return condition;
    }
    
    @Override
    protected void wasActivated(SpellContext ctx)
    {
        condition.getValue(ctx).ifPresent(condition ->
        {
            if(!condition)
            {
                ctx.deactivate(activation);
            }
        });
    }
}
