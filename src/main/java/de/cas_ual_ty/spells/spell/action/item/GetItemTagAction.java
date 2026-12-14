package de.cas_ual_ty.spells.spell.action.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
        return RecordCodecBuilder.create(instance -> instance.group(
                activationCodec(),
                sourceCodec(),
                Codec.STRING.fieldOf(ParamNames.var("tag")).forGetter(GetItemTagAction::getTag)
        ).apply(instance, (activation, source, tag) -> new GetItemTagAction(type, activation, source, tag)));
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
