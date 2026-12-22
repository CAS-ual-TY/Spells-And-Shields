package de.cas_ual_ty.spells.capability;

import de.cas_ual_ty.spells.network.ProgressSyncMessage;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * Progress counters of a player: free IDs (eg. {@code mypack:fireball_hits}) to amounts, counted by spells
 * ({@code add_progress}, {@code set_progress}) and checked by the {@code progress} learn requirement. Never below 0.
 * Requirements are evaluated on the server; the player's own counters are also synced to them (for tooltips, {@code {progress:<id>}}),
 * so change them through {@link #modify}. Kept on death unless {@code SpellsConfig.RESET_PROGRESS_ON_DEATH}.
 */
public class ProgressHolder implements INBTSerializable<CompoundTag>
{
    protected final Map<ResourceLocation, Integer> progress = new TreeMap<>();

    public int get(ResourceLocation id)
    {
        return progress.getOrDefault(id, 0);
    }

    public void set(ResourceLocation id, int amount)
    {
        if(amount <= 0)
        {
            progress.remove(id);
        }
        else
        {
            progress.put(id, amount);
        }
    }

    public void add(ResourceLocation id, int amount)
    {
        long sum = (long) get(id) + amount;
        set(id, (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, sum)));
    }

    public void reset(ResourceLocation id)
    {
        progress.remove(id);
    }

    public void resetAll()
    {
        progress.clear();
    }

    public Map<ResourceLocation, Integer> getAll()
    {
        return Collections.unmodifiableMap(progress);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider)
    {
        CompoundTag tag = new CompoundTag();
        progress.forEach((id, amount) -> tag.putInt(id.toString(), amount));
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag)
    {
        progress.clear();

        for(String key : tag.getAllKeys())
        {
            ResourceLocation id = ResourceLocation.tryParse(key);

            if(id != null)
            {
                set(id, tag.getInt(key));
            }
        }
    }

    /**
     * Changes the player's counters and syncs them to the player.
     */
    public static void modify(Player player, Consumer<ProgressHolder> change)
    {
        getHolder(player).ifPresent(holder ->
        {
            change.accept(holder);
            sendSync(player);
        });
    }

    public static void sendSync(Player player)
    {
        if(player instanceof ServerPlayer serverPlayer)
        {
            getHolder(player).ifPresent(holder -> PacketDistributor.sendToPlayer(serverPlayer, new ProgressSyncMessage(holder.serializeNBT(serverPlayer.registryAccess()))));
        }
    }

    public static Optional<ProgressHolder> getHolder(Player player)
    {
        return Optional.of(player.getData(SpellsCapabilities.PROGRESS_HOLDER.get()));
    }
}
