package de.cas_ual_ty.spells.spell.action.control;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;

public class TerminateAction extends SpellAction
{
    public static Codec<TerminateAction> makeCodec(SpellActionType<TerminateAction> type)
    {
        ActionCodecBuilder<TerminateAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            return new TerminateAction(type, activation);
        });
    }
    
    public static TerminateAction make(Object activation)
    {
        return new TerminateAction(SpellActionTypes.TERMINATE.get(), activation.toString());
    }
    
    public TerminateAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public TerminateAction(SpellActionType<?> type, String activation)
    {
        super(type, activation);
    }
    
    @Override
    protected void wasActivated(SpellContext ctx)
    {
        ctx.terminate();
    }
}
