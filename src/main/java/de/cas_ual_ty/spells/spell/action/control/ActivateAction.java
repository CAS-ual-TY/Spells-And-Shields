package de.cas_ual_ty.spells.spell.action.control;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;

public class ActivateAction extends SpellAction
{
    public static Codec<ActivateAction> makeCodec(SpellActionType<ActivateAction> type)
    {
        ActionCodecBuilder<ActivateAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.interactedActivation("to_activate")), ActivateAction::getToActivate);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var toActivate = values.get(field1);
            return new ActivateAction(type, activation, toActivate);
        });
    }
    
    public static ActivateAction make(Object activation, Object toActivate)
    {
        return new ActivateAction(SpellActionTypes.ACTIVATE.get(), activation.toString(), toActivate.toString());
    }
    
    protected String toActivate;
    
    public ActivateAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public ActivateAction(SpellActionType<?> type, String activation, String toActivate)
    {
        super(type, activation);
        this.toActivate = toActivate;
    }
    
    public String getToActivate()
    {
        return toActivate;
    }
    
    @Override
    protected void wasActivated(SpellContext ctx)
    {
        ctx.activate(toActivate);
    }
}
