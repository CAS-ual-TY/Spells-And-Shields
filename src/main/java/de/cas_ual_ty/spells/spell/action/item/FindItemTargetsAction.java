package de.cas_ual_ty.spells.spell.action.item;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.ItemTarget;
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class FindItemTargetsAction extends AffectTypeAction<PlayerTarget>
{
    public static Codec<FindItemTargetsAction> makeCodec(SpellActionType<FindItemTargetsAction> type)
    {
        ActionCodecBuilder<FindItemTargetsAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().refCodec().fieldOf(ParamNames.paramBoolean("must_be_in_hand")), FindItemTargetsAction::getMustBeInHand);
        var field3 = codecBuilder.field(ItemStack.CODEC.fieldOf("item"), FindItemTargetsAction::getItem);
        var field4 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.destinationTarget("found_items")), FindItemTargetsAction::getFoundItems);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var target = values.get(field1);
            var mustBeInHand = values.get(field2);
            var item = values.get(field3);
            var foundItems = values.get(field4);
            return new FindItemTargetsAction(type, activation, target, mustBeInHand, item, foundItems);
        });
    }
    
    public static FindItemTargetsAction make(Object activation, Object multiTargets, DynamicCtxVar<Boolean> mustBeInHand, ItemStack item, String foundItems)
    {
        return new FindItemTargetsAction(SpellActionTypes.FIND_ITEM_TARGETS.get(), activation.toString(), multiTargets.toString(), mustBeInHand, item, foundItems);
    }
    
    protected DynamicCtxVar<Boolean> mustBeInHand;
    protected ItemStack item;
    protected String foundItems;
    
    public FindItemTargetsAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public FindItemTargetsAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Boolean> mustBeInHand, ItemStack item, String foundItems)
    {
        super(type, activation, multiTargets);
        this.mustBeInHand = mustBeInHand;
        this.item = item;
        this.foundItems = foundItems;
    }
    
    public DynamicCtxVar<Boolean> getMustBeInHand()
    {
        return mustBeInHand;
    }
    
    public ItemStack getItem()
    {
        return item;
    }
    
    public String getFoundItems()
    {
        return foundItems;
    }
    
    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, PlayerTarget playerTarget)
    {
        mustBeInHand.getValue(ctx).ifPresent(mustBeInHand ->
        {
            Player player = playerTarget.getPlayer();
            TargetGroup foundItems = ctx.getOrCreateTargetGroup(this.foundItems);
            
            if(mustBeInHand)
            {
                for(EquipmentSlot slot : EquipmentSlot.values())
                {
                    if(slot.getType() != EquipmentSlot.Type.HAND)
                    {
                        continue;
                    }
                    
                    ItemStack itemStack = player.getItemBySlot(slot);
                    
                    if(itemStack.is(item.getItem()) && itemStack.getCount() >= item.getCount() && ItemStack.isSameItemSameComponents(itemStack, item))
                    {
                        foundItems.addTargets(ItemTarget.of(ctx.level, itemStack, newItem -> player.setItemSlot(slot, newItem), player.isCreative()));
                    }
                }
            }
            else
            {
                for(int i = 0; i < player.getInventory().getContainerSize(); i++)
                {
                    ItemStack itemStack = player.getInventory().getItem(i);
                    
                    if(itemStack.is(item.getItem()) && itemStack.getCount() >= item.getCount() && ItemStack.isSameItemSameComponents(itemStack, item))
                    {
                        final int finalI = i;
                        foundItems.addTargets(ItemTarget.of(ctx.level, itemStack, newItem -> player.getInventory().setItem(finalI, newItem), player.isCreative()));
                    }
                }
                
                for(EquipmentSlot slot : EquipmentSlot.values())
                {
                    if(slot == EquipmentSlot.MAINHAND)
                    {
                        continue;
                    }
                    
                    ItemStack itemStack = player.getItemBySlot(slot);
                    
                    if(itemStack.is(item.getItem()) && itemStack.getCount() >= item.getCount() && ItemStack.isSameItemSameComponents(itemStack, item))
                    {
                        foundItems.addTargets(ItemTarget.of(ctx.level, itemStack, newItem -> player.setItemSlot(slot, newItem), player.isCreative()));
                    }
                }
            }
        });
    }
}
