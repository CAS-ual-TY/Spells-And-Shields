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
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class PlayerHasItemsAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<PlayerHasItemsAction> makeCodec(SpellActionType<PlayerHasItemsAction> type)
    {
        ActionCodecBuilder<PlayerHasItemsAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("item")), PlayerHasItemsAction::getItem);
        var field3 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("amount")), PlayerHasItemsAction::getAmount);
        var field4 = codecBuilder.field(CtxVarTypes.TAG.get().optionalRefCodec(ParamNames.paramTag("tag")), PlayerHasItemsAction::getTag);
        var field5 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().refCodec().fieldOf(ParamNames.paramBoolean("must_be_in_hand")), PlayerHasItemsAction::getMustBeInHand);
        var field6 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().refCodec().fieldOf(ParamNames.paramBoolean("creative_bypass")), PlayerHasItemsAction::getCreativeBypass);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var item = values.get(field2);
            var amount = values.get(field3);
            var tag = values.get(field4);
            var mustBeInHand = values.get(field5);
            var creativeBypass = values.get(field6);
            return new PlayerHasItemsAction(type, activation, source, item, amount, tag, mustBeInHand, creativeBypass);
        });
    }
    
    public static PlayerHasItemsAction make(Object activation, Object source, DynamicCtxVar<String> item, DynamicCtxVar<Integer> amount, @Nullable DynamicCtxVar<CompoundTag> tag, DynamicCtxVar<Boolean> mustBeInHand, DynamicCtxVar<Boolean> creativeBypass)
    {
        return new PlayerHasItemsAction(SpellActionTypes.PLAYER_HAS_ITEMS.get(), activation.toString(), source.toString(), item, amount, tag, mustBeInHand, creativeBypass);
    }
    
    protected DynamicCtxVar<String> item;
    protected DynamicCtxVar<Integer> amount;
    protected DynamicCtxVar<CompoundTag> tag;
    protected DynamicCtxVar<Boolean> mustBeInHand;
    protected DynamicCtxVar<Boolean> creativeBypass;
    
    public PlayerHasItemsAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public PlayerHasItemsAction(SpellActionType<?> type, String activation, String source, DynamicCtxVar<String> item, DynamicCtxVar<Integer> amount, DynamicCtxVar<CompoundTag> tag, DynamicCtxVar<Boolean> mustBeInHand, DynamicCtxVar<Boolean> creativeBypass)
    {
        super(type, activation, source);
        this.item = item;
        this.amount = amount;
        this.tag = tag;
        this.mustBeInHand = mustBeInHand;
        this.creativeBypass = creativeBypass;
    }
    
    public DynamicCtxVar<String> getItem()
    {
        return item;
    }
    
    public DynamicCtxVar<Integer> getAmount()
    {
        return amount;
    }
    
    public DynamicCtxVar<CompoundTag> getTag()
    {
        return tag;
    }
    
    public DynamicCtxVar<Boolean> getMustBeInHand()
    {
        return mustBeInHand;
    }
    
    public DynamicCtxVar<Boolean> getCreativeBypass()
    {
        return creativeBypass;
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PlayerTarget playerTarget)
    {
        SpellsUtil.stringToObject(ctx, item, BuiltInRegistries.ITEM).ifPresent(item ->
        {
            amount.getValue(ctx).ifPresent(amount ->
            {
                mustBeInHand.getValue(ctx).ifPresent(mustBeInHand ->
                {
                    creativeBypass.getValue(ctx).ifPresent(creativeBypass ->
                    {
                        Player player = playerTarget.getPlayer();
                        
                        if(creativeBypass && player.isCreative())
                        {
                            return;
                        }
                        
                        List<ItemStack> items;
                        if(mustBeInHand)
                        {
                            items = List.of(player.getMainHandItem(), player.getOffhandItem());
                        }
                        else
                        {
                            items = new ArrayList<>(player.getInventory().items.size());
                            items.addAll(player.getInventory().items);
                            items.addAll(player.getInventory().offhand);
                        }
                        
                        CompoundTag tag = this.tag.getValue(ctx).orElse(null);
                        
                        int count = 0;
                        
                        for(ItemStack i : items)
                        {
                            if(i.getItem() == item && (tag == null || tag.isEmpty() || (i.get(DataComponents.CUSTOM_DATA) != null && tag.equals(i.get(DataComponents.CUSTOM_DATA).copyTag()))))
                            {
                                count += i.getCount();
                            }
                            
                            if(count >= amount)
                            {
                                return;
                            }
                        }
                        
                        ctx.deactivate(activation);
                    });
                });
            });
        });
    }
    
    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }
}
