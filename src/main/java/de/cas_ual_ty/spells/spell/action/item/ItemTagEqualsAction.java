package de.cas_ual_ty.spells.spell.action.item;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.ItemTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ItemTagEqualsAction extends AffectSingleTypeAction<ItemTarget>
{
    public static Codec<ItemTagEqualsAction> makeCodec(SpellActionType<ItemTagEqualsAction> type)
    {
        ActionCodecBuilder<ItemTagEqualsAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(TagKey.codec(BuiltInRegistries.ITEM.key()).fieldOf("item_tag"), ItemTagEqualsAction::getItemTag);
        var field3 = codecBuilder.optionalField(CtxVarTypes.INT.get().refCodec(), ParamNames.paramInt("minimum_count"), CtxVarTypes.INT.get().immediate(-1), ItemTagEqualsAction::getMinimumCount);
        var field4 = codecBuilder.optionalField(CtxVarTypes.INT.get().refCodec(), ParamNames.paramInt("minimum_durability"), CtxVarTypes.INT.get().immediate(-1), ItemTagEqualsAction::getMinimumDurability);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var itemTag = values.get(field2);
            var minimumCount = values.get(field3);
            var minimumDurability = values.get(field4);
            return new ItemTagEqualsAction(type, activation, singleTarget, itemTag, minimumCount, minimumDurability);
        });
    }
    
    public static ItemTagEqualsAction make(Object activation, Object singleTarget, TagKey<Item> itemTag, DynamicCtxVar<Integer> minimumCount, DynamicCtxVar<Integer> minimumDurability)
    {
        return new ItemTagEqualsAction(SpellActionTypes.ITEM_TAG_EQUALS.get(), activation.toString(), singleTarget.toString(), itemTag, minimumCount, minimumDurability);
    }
    
    protected TagKey<Item> itemTag;
    protected DynamicCtxVar<Integer> minimumCount;
    protected DynamicCtxVar<Integer> minimumDurability;
    
    public ItemTagEqualsAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public ItemTagEqualsAction(SpellActionType<?> type, String activation, String singleTarget, TagKey<Item> itemTag, DynamicCtxVar<Integer> minimumCount, DynamicCtxVar<Integer> minimumDurability)
    {
        super(type, activation, singleTarget);
        this.itemTag = itemTag;
        this.minimumCount = minimumCount;
        this.minimumDurability = minimumDurability;
    }
    
    public TagKey<Item> getItemTag()
    {
        return itemTag;
    }
    
    public DynamicCtxVar<Integer> getMinimumCount()
    {
        return minimumCount;
    }
    
    public DynamicCtxVar<Integer> getMinimumDurability()
    {
        return minimumDurability;
    }
    
    @Override
    public ITargetType<ItemTarget> getAffectedType()
    {
        return TargetTypes.ITEM.get();
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, ItemTarget itemTarget)
    {
        minimumCount.getValue(ctx).ifPresent(minimumCount ->
        {
            minimumDurability.getValue(ctx).ifPresent(minimumDurability ->
            {
                if(!itemTarget.getItem().is(itemTag))
                {
                    ctx.deactivate(activation);
                    return;
                }
                
                if(minimumCount >= 0 && itemTarget.getItem().getCount() < minimumCount)
                {
                    ctx.deactivate(activation);
                    return;
                }
                
                if(minimumDurability >= 0 && itemTarget.getItem().getMaxDamage() - itemTarget.getItem().getDamageValue() < minimumDurability)
                {
                    ctx.deactivate(activation);
                }
            });
        });
    }
}
