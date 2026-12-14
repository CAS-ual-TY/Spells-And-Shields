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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;

public class GetItemAttributesAction extends GetTargetAttributeAction<ItemTarget>
{
    public static Codec<GetItemAttributesAction> makeCodec(SpellActionType<GetItemAttributesAction> type)
    {
        return RecordCodecBuilder.create(instance -> instance.group(
                activationCodec(),
                sourceCodec(),
                Codec.STRING.fieldOf(ParamNames.var("item")).forGetter(GetItemAttributesAction::getItem),
                Codec.STRING.fieldOf(ParamNames.var("amount")).forGetter(GetItemAttributesAction::getAmount),
                Codec.STRING.fieldOf(ParamNames.var("damage")).forGetter(GetItemAttributesAction::getDamage),
                Codec.STRING.fieldOf(ParamNames.var("tag")).forGetter(GetItemAttributesAction::getTag)
        ).apply(instance, (activation, source, item, amount, damage, tag) -> new GetItemAttributesAction(type, activation, source, item, amount, damage, tag)));
    }
    
    public static GetItemAttributesAction make(Object activation, Object source, String item, String amount, String damage, String tag)
    {
        return new GetItemAttributesAction(SpellActionTypes.GET_ITEM_ATTRIBUTES.get(), activation.toString(), source.toString(), item, amount, damage, tag);
    }
    
    protected String item;
    protected String amount;
    protected String damage;
    protected String tag;
    
    public GetItemAttributesAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetItemAttributesAction(SpellActionType<?> type, String activation, String source, String item, String amount, String damage, String tag)
    {
        super(type, activation, source);
        this.item = item;
        this.amount = amount;
        this.damage = damage;
        this.tag = tag;
        
        if(!item.isEmpty())
        {
            addVariableAttribute(i -> BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).toString(), CtxVarTypes.STRING.get(), item);
        }
        
        if(!amount.isEmpty())
        {
            addVariableAttribute(i -> i.getItem().getCount(), CtxVarTypes.INT.get(), amount);
        }
        
        if(!damage.isEmpty())
        {
            addVariableAttribute(i -> i.getItem().getDamageValue(), CtxVarTypes.INT.get(), damage);
        }
        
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
    
    public String getItem()
    {
        return item;
    }
    
    public String getAmount()
    {
        return amount;
    }
    
    public String getDamage()
    {
        return damage;
    }
    
    public String getTag()
    {
        return tag;
    }
}
