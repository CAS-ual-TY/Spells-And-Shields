package de.cas_ual_ty.spells.spell.action.level;

import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

/**
 * The player places a block (default state) at the target positions, like {@link PlayerHarvestBlockAction} the
 * counterpart for placing: only where the player may build (spawn protection, adventure mode, claim mods via the
 * place event) and where the block fits (the spot can be replaced, eg. air, water or grass, and no entity is in the
 * way). Does not use up items and plays no sound. Check with {@code get_block} whether it worked.
 */
public class PlayerPlaceBlockAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<PlayerPlaceBlockAction> makeCodec(SpellActionType<PlayerPlaceBlockAction> type)
    {
        ActionCodecBuilder<PlayerPlaceBlockAction> codecBuilder = new ActionCodecBuilder<>();
        var activation = codecBuilder.field(activationCodec());
        var source = codecBuilder.field(sourceCodec());
        var blocks = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.multiTarget("blocks")), PlayerPlaceBlockAction::getBlocks);
        var block = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("block")), PlayerPlaceBlockAction::getBlock);
        return codecBuilder.build(values -> new PlayerPlaceBlockAction(type, values.get(activation), values.get(source), values.get(blocks), values.get(block)));
    }

    public static PlayerPlaceBlockAction make(Object activation, Object source, Object blocks, DynamicCtxVar<String> block)
    {
        return new PlayerPlaceBlockAction(SpellActionTypes.PLAYER_PLACE_BLOCK.get(), activation.toString(), source.toString(), blocks.toString(), block);
    }

    protected String blocks;
    protected DynamicCtxVar<String> block;

    public PlayerPlaceBlockAction(SpellActionType<?> type)
    {
        super(type);
    }

    public PlayerPlaceBlockAction(SpellActionType<?> type, String activation, String source, String blocks, DynamicCtxVar<String> block)
    {
        super(type, activation, source);
        this.blocks = blocks;
        this.block = block;
    }

    public String getBlocks()
    {
        return blocks;
    }

    public DynamicCtxVar<String> getBlock()
    {
        return block;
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

            SpellsUtil.stringToObject(ctx, block, BuiltInRegistries.BLOCK).ifPresent(block ->
            {
                BlockState state = block.defaultBlockState();

                ctx.getTargetGroup(blocks).forEachType(TargetTypes.POSITION.get(), positionTarget ->
                {
                    BlockPos pos = positionTarget.getBlockPos();

                    if(level.isInWorldBounds(pos) &&
                            level.getBlockState(pos).canBeReplaced() &&
                            level.mayInteract(player, pos) &&
                            player.getAbilities().mayBuild &&
                            !player.blockActionRestricted(level, pos, player.gameMode.getGameModeForPlayer()) &&
                            state.canSurvive(level, pos) &&
                            level.isUnobstructed(state, pos, CollisionContext.empty()))
                    {
                        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
                        level.setBlock(pos, state, Block.UPDATE_ALL);

                        // claim mods cancel this: then undo
                        if(EventHooks.onBlockPlace(player, snapshot, Direction.UP))
                        {
                            snapshot.restore(Block.UPDATE_ALL);
                        }
                    }
                });
            });
        }
    }
}
