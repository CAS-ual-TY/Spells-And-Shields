package de.cas_ual_ty.spells.network;

import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.client.ClientMessageHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * All progress counters of the receiving player (only sent to the player themselves), eg. for spell tooltips.
 */
public record ProgressSyncMessage(CompoundTag progress) implements CustomPacketPayload
{
    public static final Type<ProgressSyncMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "progress_sync"));
    public static final StreamCodec<FriendlyByteBuf, ProgressSyncMessage> STREAM_CODEC = ByteBufCodecs.COMPOUND_TAG.map(ProgressSyncMessage::new, ProgressSyncMessage::progress).cast();

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public static void handle(ProgressSyncMessage msg, IPayloadContext context)
    {
        context.enqueueWork(() -> ClientMessageHandler.handleProgressSync(msg)).exceptionally(e ->
        {
            e.printStackTrace();
            return null;
        });
    }
}
