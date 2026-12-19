package de.cas_ual_ty.spells.spell.action.item;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;

public class UseItemOnBlockAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<UseItemOnBlockAction> makeCodec(SpellActionType<UseItemOnBlockAction> type)
    {
        ActionCodecBuilder<UseItemOnBlockAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.multiTarget("blocks")), UseItemOnBlockAction::getBlocks);
        var field3 = codecBuilder.field(ItemStack.CODEC.fieldOf("item"), UseItemOnBlockAction::getItem);
        var field4 = codecBuilder.optionalField(Codec.BOOL, ParamNames.paramBooleanImm("offhand"), false, UseItemOnBlockAction::getOffhand);
        var field5 = codecBuilder.optionalField(SpellsUtil.namedEnumCodec(Direction::byName, Direction::getName), "direction", Direction.UP, UseItemOnBlockAction::getDirection);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var blocks = values.get(field2);
            var item = values.get(field3);
            var offhand = values.get(field4);
            var direction = values.get(field5);
            return new UseItemOnBlockAction(type, activation, source, blocks, item, offhand, direction);
        });
    }
    
    public static UseItemOnBlockAction make(Object activation, Object source, String blocks, ItemStack item, boolean offhand, Direction direction)
    {
        return new UseItemOnBlockAction(SpellActionTypes.USE_ITEM_ON_BLOCK.get(), activation.toString(), source.toString(), blocks, item, offhand, direction);
    }
    
    protected String blocks;
    protected ItemStack item;
    protected boolean offhand;
    protected Direction direction;
    
    public UseItemOnBlockAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public UseItemOnBlockAction(SpellActionType<?> type, String activation, String source, String blocks, ItemStack item, boolean offhand, Direction direction)
    {
        super(type, activation, source);
        this.blocks = blocks;
        this.item = item;
        this.offhand = offhand;
        this.direction = direction;
    }
    
    public String getBlocks()
    {
        return blocks;
    }
    
    public ItemStack getItem()
    {
        return item;
    }
    
    public boolean getOffhand()
    {
        return offhand;
    }
    
    public Direction getDirection()
    {
        return direction;
    }
    
    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PlayerTarget playerTarget)
    {
        ctx.getTargetGroup(blocks).forEachType(TargetTypes.POSITION.get(), positionTarget ->
        {
            ItemStack item = this.item.copy();
            item.useOn(new UseOnContext(ctx.level, playerTarget.getPlayer(), offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND, item, new BlockHitResult(positionTarget.getPosition(), direction, positionTarget.getBlockPos(), false)));
        });
    }
}
