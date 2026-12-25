package de.cas_ual_ty.spells.network;

import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.capability.SpellProgressionHolder;
import de.cas_ual_ty.spells.progression.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.List;

public record RequestSpellProgressionMenuMessage(BlockPos pos) implements CustomPacketPayload
{
    public static final Type<RequestSpellProgressionMenuMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "request_progression_menu"));
    public static final StreamCodec<FriendlyByteBuf, RequestSpellProgressionMenuMessage> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> buf.writeBlockPos(msg.pos()),
            buf -> new RequestSpellProgressionMenuMessage(buf.readBlockPos())
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public static void handle(RequestSpellProgressionMenuMessage msg, IPayloadContext context)
    {
        context.enqueueWork(() ->
        {
            if(!(context.player() instanceof ServerPlayer player))
            {
                return;
            }

            // the position comes from the client; same distance as SpellProgressionMenu#stillValid, checked first so no chunk gets loaded
            if(player.hasContainerOpen() && player.distanceToSqr(Vec3.atCenterOf(msg.pos())) <= 64D && SpellsUtil.isEnchantingTable(player.level().getBlockState(msg.pos()).getBlock()))
            {
                ContainerLevelAccess access = ContainerLevelAccess.create(player.level(), msg.pos());

                SpellProgressionHolder.getSpellProgressionHolder(player).ifPresent(spellProgressionHolder ->
                {
                    access.execute((level, blockPos) ->
                    {
                        List<SpellTree> availableSpellTrees = ProgressionHelper.getStrippedSpellTrees(spellProgressionHolder, access);
                        HashMap<FullSpellNodeId, SpellStatus> progression = new HashMap<>(spellProgressionHolder.getProgression());

                        player.openMenu(new MenuProvider()
                        {
                            @Override
                            public Component getDisplayName()
                            {
                                return SpellProgressionMenu.TITLE;
                            }

                            @Override
                            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player)
                            {
                                return new SpellProgressionMenu(id, inventory, access, availableSpellTrees, progression);
                            }

                            @Override
                            public boolean shouldTriggerClientSideContainerClosingOnOpen()
                            {
                                // the client would close the enchanting screen first, which moves the mouse to the center
                                return false;
                            }
                        }, buf -> SpellProgressionSyncMessage.STREAM_CODEC.encode(buf, new SpellProgressionSyncMessage(blockPos, availableSpellTrees, progression)));
                    });
                });
            }
        }).exceptionally(e ->
        {
            e.printStackTrace();
            return null;
        });
    }
}
