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

public class GetEntityUUIDAction extends GetTargetAttributeAction<EntityTarget>
{
    public static Codec<GetEntityUUIDAction> makeCodec(SpellActionType<GetEntityUUIDAction> type)
    {
        ActionCodecBuilder<GetEntityUUIDAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.var("uuid")), GetEntityUUIDAction::getUuid);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var uuid = values.get(field2);
            return new GetEntityUUIDAction(type, activation, source, uuid);
        });
    }
    
    public static GetEntityUUIDAction make(Object activation, Object source, String uuid)
    {
        return new GetEntityUUIDAction(SpellActionTypes.GET_ENTITY_UUID.get(), activation.toString(), source.toString(), uuid);
    }
    
    protected String uuid;
    
    public GetEntityUUIDAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetEntityUUIDAction(SpellActionType<?> type, String activation, String source, String uuid)
    {
        super(type, activation, source);
        this.uuid = uuid;
        
        if(!uuid.isEmpty())
        {
            addVariableAttribute(e -> e.getEntity().getStringUUID(), CtxVarTypes.STRING.get(), uuid);
        }
    }
    
    @Override
    public ITargetType<EntityTarget> getAffectedType()
    {
        return TargetTypes.ENTITY.get();
    }
    
    public String getUuid()
    {
        return uuid;
    }
}
