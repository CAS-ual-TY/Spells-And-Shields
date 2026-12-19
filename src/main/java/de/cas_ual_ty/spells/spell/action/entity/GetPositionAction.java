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
import de.cas_ual_ty.spells.spell.target.PositionTarget;

public class GetPositionAction extends GetTargetAttributeAction<PositionTarget>
{
    public static Codec<GetPositionAction> makeCodec(SpellActionType<GetPositionAction> type)
    {
        ActionCodecBuilder<GetPositionAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.var("position")), GetPositionAction::getPosition);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var position = values.get(field2);
            return new GetPositionAction(type, activation, source, position);
        });
    }
    
    public static GetPositionAction make(Object activation, Object source, String position)
    {
        return new GetPositionAction(SpellActionTypes.GET_POSITION.get(), activation.toString(), source.toString(), position);
    }
    
    protected String position;
    
    public GetPositionAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetPositionAction(SpellActionType<?> type, String activation, String source, String position)
    {
        super(type, activation, source);
        this.position = position;
        
        if(!position.isEmpty())
        {
            addVariableAttribute(PositionTarget::getPosition, CtxVarTypes.VEC3.get(), position);
        }
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    public String getPosition()
    {
        return position;
    }
}
