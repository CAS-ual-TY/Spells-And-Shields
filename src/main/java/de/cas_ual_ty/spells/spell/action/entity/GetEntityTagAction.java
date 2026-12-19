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
import net.minecraft.nbt.CompoundTag;

public class GetEntityTagAction extends GetTargetAttributeAction<EntityTarget>
{
    public static Codec<GetEntityTagAction> makeCodec(SpellActionType<GetEntityTagAction> type)
    {
        ActionCodecBuilder<GetEntityTagAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.var("tag")), GetEntityTagAction::getTag);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var tag = values.get(field2);
            return new GetEntityTagAction(type, activation, source, tag);
        });
    }
    
    public static GetEntityTagAction make(Object activation, Object source, String tag)
    {
        return new GetEntityTagAction(SpellActionTypes.GET_ENTITY_TAG.get(), activation.toString(), source.toString(), tag);
    }
    
    protected String tag;
    
    public GetEntityTagAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetEntityTagAction(SpellActionType<?> type, String activation, String source, String tag)
    {
        super(type, activation, source);
        this.tag = tag;
        
        if(!tag.isEmpty())
        {
            addVariableAttribute(e -> e.getEntity().saveWithoutId(new CompoundTag()), CtxVarTypes.TAG.get(), tag);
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
