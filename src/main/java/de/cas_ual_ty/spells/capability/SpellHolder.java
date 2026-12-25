package de.cas_ual_ty.spells.capability;

import de.cas_ual_ty.spells.spell.SpellOverrides;
import de.cas_ual_ty.spells.network.SpellsSyncMessage;
import de.cas_ual_ty.spells.progression.FullSpellNodeId;
import de.cas_ual_ty.spells.progression.SpellTree;
import de.cas_ual_ty.spells.registers.SpellTrees;
import de.cas_ual_ty.spells.registers.Spells;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.context.BuiltinEvents;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import com.google.common.collect.ImmutableList;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class SpellHolder implements INBTSerializable<ListTag>
{
    public static final int SPELL_SLOTS = 5;
    public static final String EMPTY_SLOT = "";
    public static final String KEY_COOLDOWN = "cooldown";
    public static final String KEY_LOCK = "lock";
    /** shown on a slot instead of the cooldown while it is locked (unifont has the padlock) */
    public static final String LOCK_SYMBOL = "\uD83D\uDD12";

    protected final SpellInstance[] slots;
    protected final int[] cooldowns;
    /**
     * A second counter per slot, next to the cooldown: eg. all slots while casting. Counts down by itself like the
     * cooldown, but is shown as a lock. Spells check it themselves (has_slot_lock, check_can_cast), like cooldowns.
     */
    protected final int[] locks;
    protected Player player;
    private ListTag pendingNBT;

    public SpellHolder()
    {
        slots = new SpellInstance[SPELL_SLOTS];
        cooldowns = new int[SPELL_SLOTS];
        locks = new int[SPELL_SLOTS];
        player = null;
        pendingNBT = null;
    }

    public SpellHolder(Player player)
    {
        this();
        this.player = player;
    }

    public void initPlayer(Player player)
    {
        if(this.player == null)
        {
            this.player = player;
            if(pendingNBT != null)
            {
                ListTag tag = pendingNBT;
                pendingNBT = null;
                deserializeNBT(null, tag);
            }
        }
    }

    public int getSlots()
    {
        return SPELL_SLOTS;
    }

    public SpellInstance getSpell(int slot)
    {
        if(slot < 0 || slot >= SPELL_SLOTS)
        {
            return null;
        }
        return slots[slot];
    }

    public void setSpell(int slot, @Nullable SpellInstance spell)
    {
        if(slot < 0 || slot >= SPELL_SLOTS)
        {
            return;
        }
        if(!player.level().isClientSide)
        {
            if(cooldowns[slot] > 0 || locks[slot] > 0)
            {
                return;
            }

            if(slots[slot] != null)
            {
                slots[slot].runEquipped(player, BuiltinEvents.ON_UNEQUIP.event, slot);
            }
            if(spell != null)
            {
                spell.runEquipped(player, BuiltinEvents.ON_EQUIP.event, slot);
            }
        }
        slots[slot] = spell;
    }

    /**
     * Like {@link #setSpell}, but also changes slots that are on cooldown or locked (both are cleared), eg. for commands.
     */
    public void overrideSpell(int slot, @Nullable SpellInstance spell)
    {
        if(slot < 0 || slot >= SPELL_SLOTS)
        {
            return;
        }

        cooldowns[slot] = 0;
        locks[slot] = 0;
        setSpell(slot, spell);
    }

    public int getCooldown(int slot)
    {
        return cooldowns[slot];
    }

    /**
     * Changes every slot's cooldown at once (clamped to >= 0), with a single sync.
     */
    public void updateCooldowns(java.util.function.IntUnaryOperator update)
    {
        for(int i = 0; i < SPELL_SLOTS; ++i)
        {
            cooldowns[i] = Math.max(0, update.applyAsInt(cooldowns[i]));
        }
        sendSync();
    }

    public void setCooldown(int slot, int ticks)
    {
        cooldowns[slot] = Math.max(0, ticks);
        sendSync();
    }

    public void tickCooldowns()
    {
        for(int i = 0; i < SPELL_SLOTS; ++i)
        {
            if(cooldowns[i] > 0)
            {
                --cooldowns[i];
            }
            if(locks[i] > 0)
            {
                --locks[i];
            }
        }
    }

    public int getLock(int slot)
    {
        return locks[slot];
    }

    public void setLock(int slot, int ticks)
    {
        locks[slot] = Math.max(0, ticks);
        sendSync();
    }

    /**
     * Changes every slot's lock at once (clamped to >= 0), with a single sync.
     */
    public void updateLocks(java.util.function.IntUnaryOperator update)
    {
        for(int i = 0; i < SPELL_SLOTS; ++i)
        {
            locks[i] = Math.max(0, update.applyAsInt(locks[i]));
        }
        sendSync();
    }

    /** without sync, eg. on respawn (synced right after) */
    public void resetLocks()
    {
        Arrays.fill(locks, 0);
    }

    /**
     * What a slot shows on top of its icon (greyed out): the cooldown in seconds, or the lock symbol if the lock is
     * longer than the cooldown. Null if the slot is free.
     */
    @Nullable
    public String getSlotOverlay(int slot)
    {
        if(locks[slot] > cooldowns[slot])
        {
            return LOCK_SYMBOL;
        }
        else if(cooldowns[slot] > 0)
        {
            return String.valueOf((cooldowns[slot] + 20 - 1) / 20);
        }
        return null;
    }

    public Player getPlayer()
    {
        return player;
    }

    public void activateAll(String event)
    {
        for(int i = 0; i < getSlots(); i++)
        {
            SpellInstance s = getSpell(i);
            if(s != null)
            {
                s.runEquipped(player, event, i);
            }
        }
    }

    public int getAmountSpellEquipped(Spell spell)
    {
        int amount = 0;
        for(int i = 0; i < SPELL_SLOTS; ++i)
        {
            SpellInstance spellInstance = getSpell(i);
            if(spellInstance != null && spellInstance.getSpell().value() == spell)
            {
                amount++;
            }
        }
        return amount;
    }

    public void removeSpell(int slot)
    {
        setSpell(slot, null);
    }

    /** all slots, also those on cooldown or locked */
    public void clear()
    {
        for(int i = 0; i < SPELL_SLOTS; i++)
        {
            overrideSpell(i, null);
        }
    }

    public SpellsSyncMessage makeSyncMessage()
    {
        Registry<Spell> registry = Spells.getRegistry(player.level());
        return new SpellsSyncMessage(
                player.getId(),
                Arrays.stream(slots).map(s -> s != null ? s.getSpell().unwrap().map(ResourceKey::location, registry::getKey) : null).toArray(ResourceLocation[]::new),
                Arrays.stream(slots).map(s -> s != null ? s.getNodeId() : null).toArray(FullSpellNodeId[]::new),
                cooldowns.clone(),
                locks.clone(),
                // copies: the packet may be encoded on the netty thread
                Arrays.stream(slots).map(s -> s != null ? s.getOverrides().copy() : new SpellOverrides()).toList()
        );
    }
    
    @Override
    public ListTag serializeNBT(HolderLookup.Provider provider)
    {
        if(player == null)
        {
            return pendingNBT != null ? pendingNBT : new ListTag();
        }

        Registry<Spell> spellRegistry = Spells.getRegistry(player.level());

        ListTag list = new ListTag();
        for(int i = 0; i < SPELL_SLOTS; ++i)
        {
            CompoundTag tag = new CompoundTag();
            if(slots[i] != null)
            {
                slots[i].toNbt(tag, spellRegistry);
            }
            tag.putInt(KEY_COOLDOWN, cooldowns[i]);
            tag.putInt(KEY_LOCK, locks[i]);
            list.add(i, tag);
        }
        return list;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, ListTag tag)
    {
        if(player == null)
        {
            pendingNBT = tag;
            return;
        }

        Registry<SpellTree> spellTreeRegistry = SpellTrees.getRegistry(player.level());
        Registry<Spell> spellRegistry = Spells.getRegistry(player.level());

        if(tag.getElementType() != Tag.TAG_COMPOUND)
        {
            return;
        }

        for(int i = 0; i < SPELL_SLOTS && i < tag.size(); ++i)
        {
            CompoundTag slotTag = tag.getCompound(i);
            slots[i] = SpellInstance.fromNbt(slotTag, spellTreeRegistry, spellRegistry);
            cooldowns[i] = slotTag.getInt(KEY_COOLDOWN);
            locks[i] = slotTag.getInt(KEY_LOCK);
        }
    }

    public void sendSync()
    {
        if(player instanceof ServerPlayer serverPlayer)
        {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(serverPlayer, makeSyncMessage());
        }
    }

    public static Optional<SpellHolder> getSpellHolder(Player player)
    {
        SpellHolder holder = player.getData(SpellsCapabilities.SPELL_HOLDER.get());
        holder.initPlayer(player);
        return Optional.of(holder);
    }

    public static void registerEvents(IEventBus modEventBus)
    {
        NeoForge.EVENT_BUS.addListener(SpellHolder::onDatapackSync);
    }

    private static void onDatapackSync(OnDatapackSyncEvent event)
    {
        // event.getPlayer() == null means this fired for a /reload, broadcast to everyone -
        // that's the only case this is for. On an ordinary join it's the specific joining
        // player, whose data has already gone through the normal (already-safe) load path
        // by the time this event can fire, so there is nothing new to prune here.
        if(event.getPlayer() == null)
        {
            event.getRelevantPlayers().forEach(SpellHolder::pruneStaleReferences);
        }
    }

    private static void pruneStaleReferences(ServerPlayer player)
    {
        // round-trip both holders through NBT: their deserializeNBT already drops whatever no
        // longer resolves (spell/tree/node gone) against the currently-loaded registries - this
        // is the exact same safeguard that already applies to every ordinary load, just re-run
        // here for a player who stayed connected through a live /reload.
        RegistryAccess registryAccess = player.level().registryAccess();

        getSpellHolder(player).ifPresent(spellHolder ->
        {
            spellHolder.deserializeNBT(registryAccess, spellHolder.serializeNBT(registryAccess));
            spellHolder.sendSync();
        });
    }
}
