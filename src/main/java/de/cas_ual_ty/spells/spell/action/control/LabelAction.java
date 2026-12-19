package de.cas_ual_ty.spells.spell.action.control;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;

public class LabelAction extends SpellAction
{
    public static Codec<LabelAction> makeCodec(SpellActionType<LabelAction> type)
    {
        ActionCodecBuilder<LabelAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(Codec.STRING.fieldOf("label"), LabelAction::getLabel);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var label = values.get(field1);
            return new LabelAction(type, activation, label);
        });
    }
    
    public static LabelAction make(Object activation, String label)
    {
        return new LabelAction(SpellActionTypes.LABEL.get(), activation.toString(), label);
    }
    
    protected String label;
    
    public LabelAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public LabelAction(SpellActionType<?> type, String activation, String label)
    {
        super(type, activation);
        this.label = label;
    }
    
    public String getLabel()
    {
        return label;
    }
    
    @Override
    protected void wasActivated(SpellContext ctx)
    {
        ctx.addLabel(label, this);
    }
}
