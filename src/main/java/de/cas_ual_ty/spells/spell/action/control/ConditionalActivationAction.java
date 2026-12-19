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

public class ConditionalActivationAction extends SpellAction
{
    public static Codec<ConditionalActivationAction> makeCodec(SpellActionType<ConditionalActivationAction> type)
    {
        ActionCodecBuilder<ConditionalActivationAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.interactedActivation("to_activate")), ConditionalActivationAction::getToActivate);
        var field2 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().refCodec().fieldOf(ParamNames.paramBoolean("condition")), ConditionalActivationAction::getCondition);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var toActivate = values.get(field1);
            var condition = values.get(field2);
            return new ConditionalActivationAction(type, activation, toActivate, condition);
        });
    }
    
    public static ConditionalActivationAction make(Object activation, Object toActivate, DynamicCtxVar<Boolean> condition)
    {
        return new ConditionalActivationAction(SpellActionTypes.CONDITIONAL_ACTIVATION.get(), activation.toString(), toActivate.toString(), condition);
    }
    
    protected String toActivate;
    protected DynamicCtxVar<Boolean> condition;
    
    public ConditionalActivationAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public ConditionalActivationAction(SpellActionType<?> type, String activation, String toActivate, DynamicCtxVar<Boolean> condition)
    {
        super(type, activation);
        this.toActivate = toActivate;
        this.condition = condition;
    }
    
    public String getToActivate()
    {
        return toActivate;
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
            if(condition)
            {
                ctx.activate(toActivate);
            }
        });
    }
}
