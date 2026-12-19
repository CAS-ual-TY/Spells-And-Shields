package de.cas_ual_ty.spells.spell.action.control;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;

public class DeactivateAction extends SpellAction
{
    public static Codec<DeactivateAction> makeCodec(SpellActionType<DeactivateAction> type)
    {
        ActionCodecBuilder<DeactivateAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.interactedActivation("to_deactivate")), DeactivateAction::getToDeactivate);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var toActivate = values.get(field1);
            return new DeactivateAction(type, activation, toActivate);
        });
    }
    
    public static DeactivateAction make(Object activation, Object toDeactivate)
    {
        return new DeactivateAction(SpellActionTypes.DEACTIVATE.get(), activation.toString(), toDeactivate.toString());
    }
    
    protected String toDeactivate;
    
    public DeactivateAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public DeactivateAction(SpellActionType<?> type, String activation, String toDeactivate)
    {
        super(type, activation);
        this.toDeactivate = toDeactivate;
    }
    
    public String getToDeactivate()
    {
        return toDeactivate;
    }
    
    @Override
    protected void wasActivated(SpellContext ctx)
    {
        ctx.deactivate(toDeactivate);
    }
}
