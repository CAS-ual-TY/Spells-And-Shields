package de.cas_ual_ty.spells.spell.action.item;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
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
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class OverrideItemAction extends AffectSingleTypeAction<ItemTarget>
{
    public static Codec<OverrideItemAction> makeCodec(SpellActionType<OverrideItemAction> type)
    {
        ActionCodecBuilder<OverrideItemAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("amount")), OverrideItemAction::getAmount);
        var field3 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("damage")), OverrideItemAction::getDamage);
        var field4 = codecBuilder.field(CtxVarTypes.TAG.get().refCodec().fieldOf(ParamNames.paramTag("tag")), OverrideItemAction::getTag);
        var field5 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("item")), OverrideItemAction::getItem);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var amount = values.get(field2);
            var damage = values.get(field3);
            var tag = values.get(field4);
            var item = values.get(field5);
            return new OverrideItemAction(type, activation, singleTarget, amount, damage, tag, item);
        });
    }
    
    public static OverrideItemAction make(Object activation, Object singleTarget, DynamicCtxVar<Integer> amount, DynamicCtxVar<Integer> damage, DynamicCtxVar<CompoundTag> tag, DynamicCtxVar<String> item)
    {
        return new OverrideItemAction(SpellActionTypes.OVERRIDE_ITEM.get(), activation.toString(), singleTarget.toString(), amount, damage, tag, item);
    }
    
    protected DynamicCtxVar<Integer> amount;
    protected DynamicCtxVar<Integer> damage;
    protected DynamicCtxVar<CompoundTag> tag;
    protected DynamicCtxVar<String> item;
    
    public OverrideItemAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public OverrideItemAction(SpellActionType<?> type, String activation, String singleTarget, DynamicCtxVar<Integer> amount, DynamicCtxVar<Integer> damage, DynamicCtxVar<CompoundTag> tag, DynamicCtxVar<String> item)
    {
        super(type, activation, singleTarget);
        this.amount = amount;
        this.damage = damage;
        this.tag = tag;
        this.item = item;
    }
    
    public DynamicCtxVar<Integer> getAmount()
    {
        return amount;
    }
    
    public DynamicCtxVar<Integer> getDamage()
    {
        return damage;
    }
    
    public DynamicCtxVar<CompoundTag> getTag()
    {
        return tag;
    }
    
    public DynamicCtxVar<String> getItem()
    {
        return item;
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, ItemTarget itemTarget)
    {
        SpellsUtil.stringToObject(ctx, item, BuiltInRegistries.ITEM).ifPresent(item ->
        {
            ItemStack newStack = new ItemStack(item);
            
            amount.getValue(ctx).ifPresent(amount ->
            {
                if(amount >= 0)
                {
                    newStack.setCount(amount);
                }
            });
            
            if(newStack.isEmpty())
            {
                return;
            }
            
            damage.getValue(ctx).ifPresent(damage ->
            {
                // only on items that have durability, others would not stack with normal ones anymore
                if(damage >= 0 && newStack.has(DataComponents.MAX_DAMAGE))
                {
                    newStack.setDamageValue(damage);
                }
            });
            
            tag.getValue(ctx).ifPresent(t -> CustomData.set(DataComponents.CUSTOM_DATA, newStack, t));
            
            itemTarget.modify(newStack);
        });
    }
    
    @Override
    public ITargetType<ItemTarget> getAffectedType()
    {
        return TargetTypes.ITEM.get();
    }
}
