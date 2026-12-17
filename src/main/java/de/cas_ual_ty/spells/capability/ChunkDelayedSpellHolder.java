package de.cas_ual_ty.spells.capability;

import de.cas_ual_ty.spells.progression.SpellTree;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellTrees;
import de.cas_ual_ty.spells.registers.Spells;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.context.BuiltinEvents;
import de.cas_ual_ty.spells.spell.context.BuiltinVariables;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.target.Target;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

import javax.annotation.Nullable;

/**
 * World attachments: delayed spells living on a position in the world instead of on an entity, stored on the
 * chunk containing that position. The positional counterpart to {@link DelayedSpellHolder} - same lifecycle
 * (time only passes while the chunk is loaded, {@code holder_unloaded} fires when it unloads, exactly like an
 * entity being unloaded), same {@link DelayedSpellHolder.DelayedSpell} entries, but every entry additionally
 * remembers the position it was put on, which becomes the {@code holder} target when it runs.
 * <p>
 * Only chunks that actually hold entries are ticked - see {@link #ACTIVE_CHUNKS}.
 */
public class ChunkDelayedSpellHolder implements INBTSerializable<ListTag>
{
    // loaded chunks per level that currently hold at least one entry - the only ones ticked every level tick
    private static final Map<ServerLevel, Set<LevelChunk>> ACTIVE_CHUNKS = new HashMap<>();

    private LevelChunk chunk;
    private LinkedList<PositionedDelayedSpell> spells;
    private ListTag pendingNBT;

    public ChunkDelayedSpellHolder()
    {
        chunk = null;
        spells = new LinkedList<>();
        pendingNBT = null;
    }

    public boolean hasActive()
    {
        return !spells.isEmpty();
    }

    public void initChunk(LevelChunk chunk)
    {
        if(this.chunk == null)
        {
            this.chunk = chunk;
            if(pendingNBT != null)
            {
                ListTag tag = pendingNBT;
                pendingNBT = null;
                deserializeNBT(null, tag);
            }
        }
    }

    public LevelChunk getChunk()
    {
        return chunk;
    }

    private void activate(PositionedDelayedSpell spell)
    {
        activate(spell, spell.delayed().activation, ctx -> {}, ctx -> {});
    }

    /** the main activation, ahead of time: removed by remove_delayed_spell with force_activate */
    private void activateForced(PositionedDelayedSpell spell)
    {
        activate(spell, spell.delayed().activation, ctx -> ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), BuiltinVariables.DELAY_FORCED.name, true), ctx -> {});
    }

    private void activate(PositionedDelayedSpell spell, String activation, Consumer<SpellContext> toContext, Consumer<SpellContext> fromContext)
    {
        SpellInstance s = spell.delayed().spell;
        if(s != null && !activation.isEmpty())
        {
            Level level = chunk.getLevel();
            s.runDelayed(level, Target.of(level, spell.position()), activation, spell.delayed().getTime(), spell.delayed().capturedVariables, spell.delayed().uuid, ctx ->
            {
                ctx.setDelayedOwnerUuid(spell.delayed().ownerUuid);
                ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), BuiltinVariables.DELAY_FORCED.name, false);
                toContext.accept(ctx);
            }, fromContext);
        }
    }

    public void addDelayedSpell(Vec3 position, SpellInstance spell, UUID uuid, String activation, int tickTime, Map<String, String> map, CompoundTag capturedVariables, @Nullable UUID ownerUuid)
    {
        spells.add(new PositionedDelayedSpell(position, new DelayedSpellHolder.DelayedSpell(spell, uuid, activation, tickTime, map, capturedVariables, ownerUuid)));
        chunk.setUnsaved(true);

        if(chunk.getLevel() instanceof ServerLevel level)
        {
            ACTIVE_CHUNKS.computeIfAbsent(level, l -> new HashSet<>()).add(chunk);
        }
    }

    public boolean hasDelayedSpell(UUID uuid)
    {
        return uuid != null && spells.stream().anyMatch(s -> uuid.equals(s.delayed().uuid));
    }

    public boolean removeDelayedSpell(UUID uuid, boolean forceActivate)
    {
        if(uuid == null)
        {
            return false;
        }

        LinkedList<PositionedDelayedSpell> theSpells = spells;
        spells = new LinkedList<>();
        boolean removed = false;

        for(PositionedDelayedSpell spell : theSpells)
        {
            if(!removed && uuid.equals(spell.delayed().uuid))
            {
                if(forceActivate)
                {
                    activateForced(spell);
                }
                removed = true;
            }
            else
            {
                spells.add(spell);
            }
        }

        if(removed)
        {
            chunk.setUnsaved(true);
        }

        return removed;
    }

    public void activateEvent(String event, Consumer<SpellContext> toContext, Consumer<SpellContext> fromContext)
    {
        activateEvent(event, spell -> true, toContext, fromContext);
    }

    /**
     * Like {@link #activateEvent(String, Consumer, Consumer)}, but only for delayed spells matching {@code filter}.
     */
    public void activateEvent(String event, Predicate<DelayedSpellHolder.DelayedSpell> filter, Consumer<SpellContext> toContext, Consumer<SpellContext> fromContext)
    {
        LinkedList<PositionedDelayedSpell> theSpells = spells;
        spells = new LinkedList<>();

        for(PositionedDelayedSpell spell : theSpells)
        {
            String activation = spell.delayed().eventsMap.getOrDefault(event, null);
            if(activation != null && filter.test(spell.delayed()))
            {
                activate(spell, activation, toContext, fromContext);
            }
            spells.add(spell);
        }
    }

    public void tick()
    {
        LinkedList<PositionedDelayedSpell> theSpells = spells;
        spells = new LinkedList<>();

        for(PositionedDelayedSpell spell : theSpells)
        {
            if(spell.delayed().tick())
            {
                activate(spell);
            }
            else
            {
                spells.add(spell);
            }
        }

        // the remaining time of every entry changed
        chunk.setUnsaved(true);
    }

    @Override
    public ListTag serializeNBT(HolderLookup.Provider provider)
    {
        if(chunk == null)
        {
            return pendingNBT != null ? pendingNBT : new ListTag();
        }

        Registry<Spell> spellRegistry = Spells.getRegistry(chunk.getLevel());
        ListTag tag = new ListTag();

        for(PositionedDelayedSpell spell : spells)
        {
            CompoundTag entry = spell.delayed().serializeNBT(spellRegistry);
            entry.putDouble("x", spell.position().x);
            entry.putDouble("y", spell.position().y);
            entry.putDouble("z", spell.position().z);
            tag.add(entry);
        }

        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, ListTag nbt)
    {
        if(chunk == null)
        {
            pendingNBT = nbt;
            return;
        }

        spells.clear();

        Registry<SpellTree> spellTreeRegistry = SpellTrees.getRegistry(chunk.getLevel());
        Registry<Spell> spellRegistry = Spells.getRegistry(chunk.getLevel());

        nbt.stream()
                .filter(t -> t instanceof CompoundTag)
                .map(t -> (CompoundTag) t)
                .map(t -> new PositionedDelayedSpell(new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z")), new DelayedSpellHolder.DelayedSpell(t, spellTreeRegistry, spellRegistry)))
                .filter(s -> s.delayed().spell != null)
                .forEach(spells::add);
    }

    /**
     * The holder of the chunk containing {@code position}, initialized for that chunk. Only for server levels -
     * world attachments are purely server-side.
     */
    public static Optional<ChunkDelayedSpellHolder> getHolder(Level level, Vec3 position)
    {
        if(!(level instanceof ServerLevel))
        {
            return Optional.empty();
        }

        return Optional.of(getHolder(level.getChunkAt(BlockPos.containing(position))));
    }

    public static ChunkDelayedSpellHolder getHolder(LevelChunk chunk)
    {
        ChunkDelayedSpellHolder holder = chunk.getData(SpellsCapabilities.CHUNK_DELAYED_SPELL_HOLDER.get());
        holder.initChunk(chunk);
        return holder;
    }

    /**
     * Runs {@code consumer} for every holder in {@code level} that currently has entries (eg. for level-wide events
     * like {@code owner_left_dimension}).
     */
    public static void forEachActive(ServerLevel level, Consumer<ChunkDelayedSpellHolder> consumer)
    {
        Set<LevelChunk> chunks = ACTIVE_CHUNKS.get(level);

        if(chunks != null)
        {
            // snapshot: running spells may add entries to other chunks
            for(LevelChunk chunk : new ArrayList<>(chunks))
            {
                consumer.accept(getHolder(chunk));
            }
        }
    }

    public static void registerEvents(IEventBus modEventBus)
    {
        NeoForge.EVENT_BUS.addListener(ChunkDelayedSpellHolder::chunkLoad);
        NeoForge.EVENT_BUS.addListener(ChunkDelayedSpellHolder::chunkUnload);
        NeoForge.EVENT_BUS.addListener(ChunkDelayedSpellHolder::levelUnload);
        NeoForge.EVENT_BUS.addListener(ChunkDelayedSpellHolder::levelTick);
        NeoForge.EVENT_BUS.addListener(ChunkDelayedSpellHolder::onDatapackSync);
    }

    private static void chunkLoad(ChunkEvent.Load event)
    {
        if(event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk && chunk.hasData(SpellsCapabilities.CHUNK_DELAYED_SPELL_HOLDER.get()))
        {
            if(getHolder(chunk).hasActive())
            {
                ACTIVE_CHUNKS.computeIfAbsent(level, l -> new HashSet<>()).add(chunk);
            }
        }
    }

    private static void chunkUnload(ChunkEvent.Unload event)
    {
        if(event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk)
        {
            Set<LevelChunk> chunks = ACTIVE_CHUNKS.get(level);

            if(chunks != null && chunks.remove(chunk))
            {
                // same as an entity being unloaded to its chunk - the entries pause until the chunk loads again
                getHolder(chunk).activateEvent(BuiltinEvents.HOLDER_UNLOADED.event, ctx -> {}, ctx -> {});
            }
        }
    }

    private static void levelUnload(LevelEvent.Unload event)
    {
        if(event.getLevel() instanceof ServerLevel level)
        {
            ACTIVE_CHUNKS.remove(level);
        }
    }

    private static void levelTick(LevelTickEvent.Post event)
    {
        if(event.getLevel() instanceof ServerLevel level)
        {
            Set<LevelChunk> chunks = ACTIVE_CHUNKS.get(level);

            if(chunks == null || chunks.isEmpty())
            {
                return;
            }

            // snapshot: running spells may add entries to (and so activate) other chunks
            for(LevelChunk chunk : new ArrayList<>(chunks))
            {
                ChunkDelayedSpellHolder holder = getHolder(chunk);
                holder.tick();

                if(!holder.hasActive())
                {
                    chunks.remove(chunk);
                }
            }
        }
    }

    private static void onDatapackSync(OnDatapackSyncEvent event)
    {
        // same as DelayedSpellHolder: on /reload re-resolve every entry against the new spell registries
        if(event.getPlayer() != null)
        {
            return;
        }

        for(ServerLevel level : event.getPlayerList().getServer().getAllLevels())
        {
            HolderLookup.Provider provider = level.registryAccess();
            forEachActive(level, holder -> holder.deserializeNBT(provider, holder.serializeNBT(provider)));
        }
    }

    public record PositionedDelayedSpell(Vec3 position, DelayedSpellHolder.DelayedSpell delayed)
    {
    }
}
