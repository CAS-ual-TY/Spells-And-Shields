package de.cas_ual_ty.spells.spell.action.entity;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.capability.ExtraTagHolder;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.GetTargetAttributeAction;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;

public class GetEntityExtraTagAction extends GetTargetAttributeAction<EntityTarget>
{
    public static Codec<GetEntityExtraTagAction> makeCodec(SpellActionType<GetEntityExtraTagAction> type)
    {
        ActionCodecBuilder<GetEntityExtraTagAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.var("tag")), GetEntityExtraTagAction::getTag);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var tag = values.get(field2);
            return new GetEntityExtraTagAction(type, activation, source, tag);
        });
    }
    
    public static GetEntityExtraTagAction make(Object activation, Object source, String tag)
    {
        return new GetEntityExtraTagAction(SpellActionTypes.GET_ENTITY_EXTRA_TAG.get(), activation.toString(), source.toString(), tag);
    }
    
    protected String tag;
    
    public GetEntityExtraTagAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetEntityExtraTagAction(SpellActionType<?> type, String activation, String source, String tag)
    {
        super(type, activation, source);
        this.tag = tag;
        
        if(!tag.isEmpty())
        {
            addVariableAttribute(e -> ExtraTagHolder.getHolder(e.getEntity()).map(ExtraTagHolder::getExtraTag).orElse(null), CtxVarTypes.TAG.get(), tag);
        }
    }
    
    @Override
    public ITargetType<EntityTarget> getAffectedType()
    {
        return TargetTypes.ENTITY.get();
    }
    
    public String getTag()
    {
        return tag;
    }
}
