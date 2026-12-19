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
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class TryConsumeItemByTagAction extends AffectTypeAction<PlayerTarget>
{
    public static Codec<TryConsumeItemByTagAction> makeCodec(SpellActionType<TryConsumeItemByTagAction> type)
    {
        ActionCodecBuilder<TryConsumeItemByTagAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().refCodec().fieldOf(ParamNames.paramBoolean("must_be_in_hand")), TryConsumeItemByTagAction::getMustBeInHand);
        var field3 = codecBuilder.field(TagKey.codec(BuiltInRegistries.ITEM.key()).fieldOf("item_tag"), TryConsumeItemByTagAction::getItemTag);
        var field4 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("count")), TryConsumeItemByTagAction::getCount);
        var field5 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().optionalRefCodec(ParamNames.paramBoolean("creative_bypass"), true), TryConsumeItemByTagAction::getCreativeBypass, ParamNames.paramBoolean("creative_bypass"), CtxVarTypes.BOOLEAN.get().refCodec(), CtxVarTypes.BOOLEAN.get().immediate(true));
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var target = values.get(field1);
            var mustBeInHand = values.get(field2);
            var itemTag = values.get(field3);
            var count = values.get(field4);
            var creativeBypass = values.get(field5);
            return new TryConsumeItemByTagAction(type, activation, target, mustBeInHand, itemTag, count, creativeBypass);
        });
    }

    public static TryConsumeItemByTagAction make(Object activation, Object targets, DynamicCtxVar<Boolean> mustBeInHand, TagKey<Item> itemTag, DynamicCtxVar<Integer> count)
    {
        return make(activation, targets, mustBeInHand, itemTag, count, CtxVarTypes.BOOLEAN.get().immediate(true));
    }

    public static TryConsumeItemByTagAction make(Object activation, Object targets, DynamicCtxVar<Boolean> mustBeInHand, TagKey<Item> itemTag, DynamicCtxVar<Integer> count, DynamicCtxVar<Boolean> creativeBypass)
    {
        return new TryConsumeItemByTagAction(SpellActionTypes.TRY_CONSUME_ITEM_BY_TAG.get(), activation.toString(), targets.toString(), mustBeInHand, itemTag, count, creativeBypass);
    }

    protected DynamicCtxVar<Boolean> mustBeInHand;
    protected TagKey<Item> itemTag;
    protected DynamicCtxVar<Integer> count;
    protected DynamicCtxVar<Boolean> creativeBypass;

    public TryConsumeItemByTagAction(SpellActionType<?> type)
    {
        super(type);
    }

    public TryConsumeItemByTagAction(SpellActionType<?> type, String activation, String targets, DynamicCtxVar<Boolean> mustBeInHand, TagKey<Item> itemTag, DynamicCtxVar<Integer> count, DynamicCtxVar<Boolean> creativeBypass)
    {
        super(type, activation, targets);
        this.mustBeInHand = mustBeInHand;
        this.itemTag = itemTag;
        this.count = count;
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
    
    public TagKey<Item> getItemTag()
    {
        return itemTag;
    }
    
    public DynamicCtxVar<Integer> getCount()
    {
        return count;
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
            count.getValue(ctx).ifPresent(count ->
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
                    if(itemStack.is(itemTag) && itemStack.getCount() >= count)
                    {
                        if(!creative)
                        {
                            itemStack.shrink(count);
                        }

                        return;
                    }
                }

                ctx.deactivate(activation);
            });
        });
    }
}
