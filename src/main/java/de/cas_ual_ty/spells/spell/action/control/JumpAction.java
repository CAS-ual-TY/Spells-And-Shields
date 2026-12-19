package de.cas_ual_ty.spells.spell.action.control;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;

public class JumpAction extends SpellAction
{
    public static Codec<JumpAction> makeCodec(SpellActionType<JumpAction> type)
    {
        ActionCodecBuilder<JumpAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(Codec.STRING.fieldOf("label"), JumpAction::getLabel);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var label = values.get(field1);
            return new JumpAction(type, activation, label);
        });
    }
    
    public static JumpAction make(Object activation, String label)
    {
        return new JumpAction(SpellActionTypes.JUMP.get(), activation.toString(), label);
    }
    
    protected String label;
    
    public JumpAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public JumpAction(SpellActionType<?> type, String activation, String label)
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
        ctx.jumpToLabel(label);
    }
}
