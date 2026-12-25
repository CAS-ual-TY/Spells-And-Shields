package de.cas_ual_ty.spells.spell.action.item;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nullable;

public class GiveItemAction extends AffectTypeAction<PlayerTarget>
{
    public static Codec<GiveItemAction> makeCodec(SpellActionType<GiveItemAction> type)
    {
        ActionCodecBuilder<GiveItemAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.optionalField(CtxVarTypes.INT.get().refCodec(), ParamNames.paramInt("amount"), CtxVarTypes.INT.get().immediate(1), GiveItemAction::getAmount);
        var field3 = codecBuilder.optionalField(CtxVarTypes.INT.get().refCodec(), ParamNames.paramInt("damage"), CtxVarTypes.INT.get().immediate(0), GiveItemAction::getDamage);
        var field4 = codecBuilder.field(CtxVarTypes.TAG.get().optionalRefCodec(ParamNames.paramTag("tag")), GiveItemAction::getTag);
        var field5 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("item")), GiveItemAction::getItem);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var amount = values.get(field2);
            var damage = values.get(field3);
            var tag = values.get(field4);
            var item = values.get(field5);
            return new GiveItemAction(type, activation, multiTargets, amount, damage, tag, item);
        });
    }
    
    public static GiveItemAction make(Object activation, Object multiTargets, DynamicCtxVar<Integer> amount, DynamicCtxVar<Integer> damage, @Nullable DynamicCtxVar<CompoundTag> tag, DynamicCtxVar<String> item)
    {
        return new GiveItemAction(SpellActionTypes.GIVE_ITEM.get(), activation.toString(), multiTargets.toString(), amount, damage, tag, item);
    }
    
    protected DynamicCtxVar<Integer> amount;
    protected DynamicCtxVar<Integer> damage;
    protected DynamicCtxVar<CompoundTag> tag;
    protected DynamicCtxVar<String> item;
    
    public GiveItemAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GiveItemAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Integer> amount, DynamicCtxVar<Integer> damage, DynamicCtxVar<CompoundTag> tag, DynamicCtxVar<String> item)
    {
        super(type, activation, multiTargets);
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
    public void affectTarget(SpellContext ctx, TargetGroup group, PlayerTarget playerTarget)
    {
        SpellsUtil.stringToObject(ctx, item, BuiltInRegistries.ITEM).ifPresent(item ->
        {
            ItemStack itemStack = new ItemStack(item);
            
            amount.getValue(ctx).ifPresent(amount ->
            {
                if(amount >= 0)
                {
                    itemStack.setCount(amount);
                }
            });
            
            if(itemStack.isEmpty())
            {
                return;
            }
            
            damage.getValue(ctx).ifPresent(damage ->
            {
                // only on items that have durability, others would not stack with normal ones anymore
                if(damage >= 0 && itemStack.has(DataComponents.MAX_DAMAGE))
                {
                    itemStack.setDamageValue(damage);
                }
            });
            
            tag.getValue(ctx).ifPresent(t -> CustomData.set(DataComponents.CUSTOM_DATA, itemStack, t));
            
            Player player = playerTarget.getPlayer();
            
            // one legal stack at a time, whatever does not fit into the inventory is dropped
            while(!itemStack.isEmpty())
            {
                ItemStack part = itemStack.split(itemStack.getMaxStackSize());
                player.getInventory().add(part);
                
                if(!part.isEmpty())
                {
                    player.drop(part, false);
                }
            }
        });
    }
    
    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }
}
