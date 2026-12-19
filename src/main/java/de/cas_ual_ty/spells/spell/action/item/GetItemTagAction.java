package de.cas_ual_ty.spells.spell.action.item;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.GetTargetAttributeAction;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.ItemTarget;
import net.minecraft.nbt.CompoundTag;

public class GetItemTagAction extends GetTargetAttributeAction<ItemTarget>
{
    public static Codec<GetItemTagAction> makeCodec(SpellActionType<GetItemTagAction> type)
    {
        ActionCodecBuilder<GetItemTagAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.var("tag")), GetItemTagAction::getTag);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var tag = values.get(field2);
            return new GetItemTagAction(type, activation, source, tag);
        });
    }
    
    public static GetItemTagAction make(Object activation, Object source, String tag)
    {
        return new GetItemTagAction(SpellActionTypes.GET_ITEM_TAG.get(), activation.toString(), source.toString(), tag);
    }
    
    protected String tag;
    
    public GetItemTagAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetItemTagAction(SpellActionType<?> type, String activation, String source, String tag)
    {
        super(type, activation, source);
        this.tag = tag;
        
        if(!tag.isEmpty())
        {
            addVariableAttribute((ctx, i) -> (CompoundTag) i.getItem().save(ctx.level.registryAccess()), CtxVarTypes.TAG.get(), tag);
        }
    }
    
    @Override
    public ITargetType<ItemTarget> getAffectedType()
    {
        return TargetTypes.ITEM.get();
    }
    
    public String getTag()
    {
        return tag;
    }
}
