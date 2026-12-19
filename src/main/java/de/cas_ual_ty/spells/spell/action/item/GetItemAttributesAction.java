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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;

public class GetItemAttributesAction extends GetTargetAttributeAction<ItemTarget>
{
    public static Codec<GetItemAttributesAction> makeCodec(SpellActionType<GetItemAttributesAction> type)
    {
        ActionCodecBuilder<GetItemAttributesAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("item"), "", GetItemAttributesAction::getItem);
        var field3 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("amount"), "", GetItemAttributesAction::getAmount);
        var field4 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("damage"), "", GetItemAttributesAction::getDamage);
        var field5 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("tag"), "", GetItemAttributesAction::getTag);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var item = values.get(field2);
            var amount = values.get(field3);
            var damage = values.get(field4);
            var tag = values.get(field5);
            return new GetItemAttributesAction(type, activation, source, item, amount, damage, tag);
        });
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
