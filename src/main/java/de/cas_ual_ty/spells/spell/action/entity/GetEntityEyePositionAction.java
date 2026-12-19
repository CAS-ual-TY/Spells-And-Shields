package de.cas_ual_ty.spells.spell.action.entity;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.GetTargetAttributeAction;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.Target;

public class GetEntityEyePositionAction extends GetTargetAttributeAction<EntityTarget>
{
    public static Codec<GetEntityEyePositionAction> makeCodec(SpellActionType<GetEntityEyePositionAction> type)
    {
        ActionCodecBuilder<GetEntityEyePositionAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.destinationTarget("eye_position")), GetEntityEyePositionAction::getEyePosition);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var eyePosition = values.get(field2);
            return new GetEntityEyePositionAction(type, activation, source, eyePosition);
        });
    }
    
    public static GetEntityEyePositionAction make(Object activation, Object source, String eyePosition)
    {
        return new GetEntityEyePositionAction(SpellActionTypes.GET_ENTITY_EYE_POSITION.get(), activation.toString(), source.toString(), eyePosition);
    }
    
    protected String eyePosition;
    
    public GetEntityEyePositionAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetEntityEyePositionAction(SpellActionType<?> type, String activation, String source, String eyePosition)
    {
        super(type, activation, source);
        this.eyePosition = eyePosition;
        
        if(!eyePosition.isEmpty())
        {
            addTargetAttribute(e -> Target.of(e.getLevel(), e.getEntity().getEyePosition()), eyePosition);
        }
    }
    
    @Override
    public ITargetType<EntityTarget> getAffectedType()
    {
        return TargetTypes.ENTITY.get();
    }
    
    public String getEyePosition()
    {
        return eyePosition;
    }
}
