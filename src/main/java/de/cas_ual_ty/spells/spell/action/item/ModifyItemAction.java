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
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class ModifyItemAction extends AffectSingleTypeAction<ItemTarget>
{
    public static Codec<ModifyItemAction> makeCodec(SpellActionType<ModifyItemAction> type)
    {
        ActionCodecBuilder<ModifyItemAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("amount")), ModifyItemAction::getAmount);
        var field3 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("damage")), ModifyItemAction::getDamage);
        var field4 = codecBuilder.field(CtxVarTypes.TAG.get().refCodec().fieldOf(ParamNames.paramTag("tag")), ModifyItemAction::getTag);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var amount = values.get(field2);
            var damage = values.get(field3);
            var tag = values.get(field4);
            return new ModifyItemAction(type, activation, singleTarget, amount, damage, tag);
        });
    }
    
    public static ModifyItemAction make(Object activation, Object singleTarget, DynamicCtxVar<Integer> amount, DynamicCtxVar<Integer> damage, DynamicCtxVar<CompoundTag> tag)
    {
        return new ModifyItemAction(SpellActionTypes.MODIFY_ITEM.get(), activation.toString(), singleTarget.toString(), amount, damage, tag);
    }
    
    protected DynamicCtxVar<Integer> amount;
    protected DynamicCtxVar<Integer> damage;
    protected DynamicCtxVar<CompoundTag> tag;
    
    public ModifyItemAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public ModifyItemAction(SpellActionType<?> type, String activation, String singleTarget, DynamicCtxVar<Integer> amount, DynamicCtxVar<Integer> damage, DynamicCtxVar<CompoundTag> tag)
    {
        super(type, activation, singleTarget);
        this.amount = amount;
        this.damage = damage;
        this.tag = tag;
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
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, ItemTarget itemTarget)
    {
        ItemStack itemStack = itemTarget.getItem();
        
        amount.getValue(ctx).ifPresent(amount ->
        {
            if(amount >= 0)
            {
                itemStack.setCount(amount);
            }
        });
        
        damage.getValue(ctx).ifPresent(damage ->
        {
            // only on items that have durability, others would not stack with normal ones anymore
            if(damage >= 0 && itemStack.has(DataComponents.MAX_DAMAGE))
            {
                itemStack.setDamageValue(damage);
            }
        });
        
        tag.getValue(ctx).ifPresent(t -> CustomData.set(DataComponents.CUSTOM_DATA, itemStack, t));
    }
    
    @Override
    public ITargetType<ItemTarget> getAffectedType()
    {
        return TargetTypes.ITEM.get();
    }
}
