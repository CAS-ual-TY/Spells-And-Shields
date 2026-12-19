package de.cas_ual_ty.spells.spell.action.entity;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.GetTargetAttributeAction;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PlayerTarget;

public class GetIsCreativeAction extends GetTargetAttributeAction<PlayerTarget>
{
    public static Codec<GetIsCreativeAction> makeCodec(SpellActionType<GetIsCreativeAction> type)
    {
        ActionCodecBuilder<GetIsCreativeAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.var("is_creative")), GetIsCreativeAction::getIsCreative);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var isCreative = values.get(field2);
            return new GetIsCreativeAction(type, activation, source, isCreative);
        });
    }
    
    public static GetIsCreativeAction make(Object activation, Object source, String isCreative)
    {
        return new GetIsCreativeAction(SpellActionTypes.GET_IS_CREATIVE.get(), activation.toString(), source.toString(), isCreative);
    }
    
    protected String isCreative;
    
    public GetIsCreativeAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetIsCreativeAction(SpellActionType<?> type, String activation, String source, String isCreative)
    {
        super(type, activation, source);
        this.isCreative = isCreative;
        
        if(!isCreative.isEmpty())
        {
            addVariableAttribute(p -> p.getPlayer().isCreative(), CtxVarTypes.BOOLEAN.get(), isCreative);
        }
    }
    
    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }
    
    public String getIsCreative()
    {
        return isCreative;
    }
}
