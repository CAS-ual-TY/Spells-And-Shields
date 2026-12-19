package de.cas_ual_ty.spells.spell.action.entity;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.GetTargetAttributeAction;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.Target;

public class GetEntityPositionDirectionMotionAction extends GetTargetAttributeAction<EntityTarget>
{
    public static Codec<GetEntityPositionDirectionMotionAction> makeCodec(SpellActionType<GetEntityPositionDirectionMotionAction> type)
    {
        ActionCodecBuilder<GetEntityPositionDirectionMotionAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.optionalField(Codec.STRING, ParamNames.destinationTarget("position"), "", GetEntityPositionDirectionMotionAction::getPosition);
        var field3 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("direction"), "", GetEntityPositionDirectionMotionAction::getDirection);
        var field4 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("motion"), "", GetEntityPositionDirectionMotionAction::getMotion);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var position = values.get(field2);
            var direction = values.get(field3);
            var motion = values.get(field4);
            return new GetEntityPositionDirectionMotionAction(type, activation, source, position, direction, motion);
        });
    }
    
    public static GetEntityPositionDirectionMotionAction make(Object activation, Object source, String position, String direction, String motion)
    {
        return new GetEntityPositionDirectionMotionAction(SpellActionTypes.GET_ENTITY_POSITION_DIRECTION_MOTION.get(), activation.toString(), source.toString(), position, direction, motion);
    }
    
    protected String position;
    protected String direction;
    protected String motion;
    
    public GetEntityPositionDirectionMotionAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetEntityPositionDirectionMotionAction(SpellActionType<?> type, String activation, String source, String position, String direction, String motion)
    {
        super(type, activation, source);
        this.position = position;
        this.direction = direction;
        this.motion = motion;
        
        if(!position.isEmpty())
        {
            addTargetAttribute(e -> Target.of(e.getLevel(), e.getEntity().position()), position);
        }
        
        if(!direction.isEmpty())
        {
            addVariableAttribute(e -> e.getEntity().getLookAngle().normalize(), CtxVarTypes.VEC3.get(), direction);
        }
        
        if(!motion.isEmpty())
        {
            addVariableAttribute(e -> e.getEntity().getDeltaMovement(), CtxVarTypes.VEC3.get(), motion);
        }
    }
    
    @Override
    public ITargetType<EntityTarget> getAffectedType()
    {
        return TargetTypes.ENTITY.get();
    }
    
    public String getPosition()
    {
        return position;
    }
    
    public String getDirection()
    {
        return direction;
    }
    
    public String getMotion()
    {
        return motion;
    }
}
