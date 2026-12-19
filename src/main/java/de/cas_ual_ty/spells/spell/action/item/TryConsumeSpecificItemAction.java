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
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class TryConsumeSpecificItemAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<TryConsumeSpecificItemAction> makeCodec(SpellActionType<TryConsumeSpecificItemAction> type)
    {
        ActionCodecBuilder<TryConsumeSpecificItemAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().refCodec().fieldOf(ParamNames.paramBoolean("must_be_in_hand")), TryConsumeSpecificItemAction::getMustBeInHand);
        var field3 = codecBuilder.field(ItemStack.CODEC.fieldOf("item"), TryConsumeSpecificItemAction::getItem);
        var field4 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().optionalRefCodec(ParamNames.paramBoolean("creative_bypass"), true), TryConsumeSpecificItemAction::getCreativeBypass, ParamNames.paramBoolean("creative_bypass"), CtxVarTypes.BOOLEAN.get().refCodec(), CtxVarTypes.BOOLEAN.get().immediate(true));
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var mustBeInHand = values.get(field2);
            var item = values.get(field3);
            var creativeBypass = values.get(field4);
            return new TryConsumeSpecificItemAction(type, activation, singleTarget, mustBeInHand, item, creativeBypass);
        });
    }

    public static TryConsumeSpecificItemAction make(Object activation, Object singleTarget, DynamicCtxVar<Boolean> mustBeInHand, ItemStack item)
    {
        return make(activation, singleTarget, mustBeInHand, item, CtxVarTypes.BOOLEAN.get().immediate(true));
    }

    public static TryConsumeSpecificItemAction make(Object activation, Object singleTarget, DynamicCtxVar<Boolean> mustBeInHand, ItemStack item, DynamicCtxVar<Boolean> creativeBypass)
    {
        return new TryConsumeSpecificItemAction(SpellActionTypes.TRY_CONSUME_SPECIFIC_ITEM.get(), activation.toString(), singleTarget.toString(), mustBeInHand, item, creativeBypass);
    }

    protected DynamicCtxVar<Boolean> mustBeInHand;
    protected ItemStack item;
    protected DynamicCtxVar<Boolean> creativeBypass;

    public TryConsumeSpecificItemAction(SpellActionType<?> type)
    {
        super(type);
    }

    public TryConsumeSpecificItemAction(SpellActionType<?> type, String activation, String singleTarget, DynamicCtxVar<Boolean> mustBeInHand, ItemStack item, DynamicCtxVar<Boolean> creativeBypass)
    {
        super(type, activation, singleTarget);
        this.mustBeInHand = mustBeInHand;
        this.item = item;
        this.creativeBypass = creativeBypass;
    }

    public DynamicCtxVar<Boolean> getCreativeBypass()
    {
        return creativeBypass;
    }
    
    public DynamicCtxVar<Boolean> getMustBeInHand()
    {
        return mustBeInHand;
    }
    
    public ItemStack getItem()
    {
        return item;
    }
    
    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PlayerTarget playerTarget)
    {
        mustBeInHand.getValue(ctx).ifPresent(mustBeInHand ->
        {
            Player player = playerTarget.getPlayer();

            // creative + bypass: pass without the item. creative without bypass: the item must be there, but is never consumed
            boolean creative = player.isCreative();

            if(creative && creativeBypass.getValue(ctx).orElse(true))
            {
                return;
            }

            List<ItemStack> candidates = new ArrayList<>();

            if(mustBeInHand)
            {
                player.getHandSlots().forEach(candidates::add);
            }
            else
            {
                candidates.addAll(player.getInventory().items);
                candidates.add(player.getOffhandItem());
            }

            for(ItemStack itemStack : candidates)
            {
                if(itemStack.is(item.getItem()) && itemStack.getCount() >= item.getCount() && ItemStack.isSameItemSameComponents(itemStack, item))
                {
                    if(!creative)
                    {
                        itemStack.shrink(item.getCount());
                    }

                    return;
                }
            }

            ctx.deactivate(activation);
        });
    }
}
