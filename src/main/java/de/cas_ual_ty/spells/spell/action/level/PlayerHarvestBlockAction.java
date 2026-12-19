package de.cas_ual_ty.spells.spell.action.level;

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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class PlayerHarvestBlockAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<PlayerHarvestBlockAction> makeCodec(SpellActionType<PlayerHarvestBlockAction> type)
    {
        ActionCodecBuilder<PlayerHarvestBlockAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.multiTarget("blocks")), PlayerHarvestBlockAction::getBlocks);
        var field3 = codecBuilder.optionalField(SpellsUtil.namedEnumCodec(Direction::byName, Direction::getName), "direction", Direction.UP, PlayerHarvestBlockAction::getDirection);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var blocks = values.get(field2);
            var direction = values.get(field3);
            return new PlayerHarvestBlockAction(type, activation, source, blocks, direction);
        });
    }
    
    public static PlayerHarvestBlockAction make(Object activation, Object source, Object blocks, Direction direction)
    {
        return new PlayerHarvestBlockAction(SpellActionTypes.PLAYER_HARVEST_BLOCK.get(), activation.toString(), source.toString(), blocks.toString(), direction);
    }
    
    protected String blocks;
    protected Direction direction;
    
    public PlayerHarvestBlockAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public PlayerHarvestBlockAction(SpellActionType<?> type, String activation, String source, String blocks, Direction direction)
    {
        super(type, activation, source);
        this.blocks = blocks;
        this.direction = direction;
    }
    
    public String getBlocks()
    {
        return blocks;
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
        if(playerTarget.getPlayer() instanceof ServerPlayer player)
        {
            Level level = ctx.level;
            
            ctx.getTargetGroup(blocks).forEachType(TargetTypes.POSITION.get(), positionTarget ->
            {
                BlockPos pos = positionTarget.getBlockPos();
                BlockState block = level.getBlockState(pos);
                
                PlayerInteractEvent.LeftClickBlock event1 = CommonHooks.onLeftClickBlock(player, pos, direction, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
                PlayerInteractEvent.LeftClickBlock event2 = CommonHooks.onLeftClickBlock(player, pos, direction, ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK);
                
                if(!event1.isCanceled() && !event2.isCanceled() &&
                        !block.isAir() && player.canInteractWithBlock(pos, 2D) &&
                        pos.getY() <= level.getMaxBuildHeight() &&
                        level.mayInteract(player, pos) &&
                        !player.blockActionRestricted(level, pos, player.gameMode.getGameModeForPlayer()) &&
                        block.getDestroySpeed(level, pos) != -1F)
                {
                    player.gameMode.destroyBlock(pos);
                }
            });
        }
    }
}
