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

public class BooleanActivationAction extends SpellAction
{
    public static Codec<BooleanActivationAction> makeCodec(SpellActionType<BooleanActivationAction> type)
    {
        ActionCodecBuilder<BooleanActivationAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.interactedActivation("to_activate")), BooleanActivationAction::getToActivate);
        var field2 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().refCodec().fieldOf(ParamNames.paramBoolean("input")), BooleanActivationAction::getOperant);
        var field3 = codecBuilder.optionalField(CtxVarTypes.BOOLEAN.get().refCodec(), ParamNames.paramBoolean("activate_if_true"), CtxVarTypes.BOOLEAN.get().immediate(true), BooleanActivationAction::getActivateIfTrue);
        var field4 = codecBuilder.optionalField(CtxVarTypes.BOOLEAN.get().refCodec(), ParamNames.paramBoolean("deactivate_if_false"), CtxVarTypes.BOOLEAN.get().immediate(false), BooleanActivationAction::getDeactivateIfFalse);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var toActivate = values.get(field1);
            var operant = values.get(field2);
            var activateIfTrue = values.get(field3);
            var deactivateIfFalse = values.get(field4);
            return new BooleanActivationAction(type, activation, toActivate, operant, activateIfTrue, deactivateIfFalse);
        });
    }
    
    public static BooleanActivationAction make(Object activation, Object toActivate, DynamicCtxVar<Boolean> operant, DynamicCtxVar<Boolean> activateIfTrue, DynamicCtxVar<Boolean> deactivateIfFalse)
    {
        return new BooleanActivationAction(SpellActionTypes.BOOLEAN_ACTIVATION.get(), activation.toString(), toActivate.toString(), operant, activateIfTrue, deactivateIfFalse);
    }
    
    protected String toActivate;
    protected DynamicCtxVar<Boolean> operant;
    protected DynamicCtxVar<Boolean> activateIfTrue;
    protected DynamicCtxVar<Boolean> deactivateIfFalse;
    
    public BooleanActivationAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public BooleanActivationAction(SpellActionType<?> type, String activation, String toActivate, DynamicCtxVar<Boolean> operant, DynamicCtxVar<Boolean> activateIfTrue, DynamicCtxVar<Boolean> deactivateIfFalse)
    {
        super(type, activation);
        this.toActivate = toActivate;
        this.operant = operant;
        this.activateIfTrue = activateIfTrue;
        this.deactivateIfFalse = deactivateIfFalse;
    }
    
    public String getToActivate()
    {
        return toActivate;
    }
    
    public DynamicCtxVar<Boolean> getOperant()
    {
        return operant;
    }
    
    public DynamicCtxVar<Boolean> getActivateIfTrue()
    {
        return activateIfTrue;
    }
    
    public DynamicCtxVar<Boolean> getDeactivateIfFalse()
    {
        return deactivateIfFalse;
    }
    
    @Override
    protected void wasActivated(SpellContext ctx)
    {
        operant.getValue(ctx).ifPresent(operant ->
        {
            if(operant)
            {
                activateIfTrue.getValue(ctx).ifPresent(activate ->
                {
                    if(activate)
                    {
                        ctx.activate(toActivate);
                    }
                });
            }
            else
            {
                deactivateIfFalse.getValue(ctx).ifPresent(deactivate ->
                {
                    if(deactivate)
                    {
                        ctx.deactivate(toActivate);
                    }
                });
            }
        });
    }
}
