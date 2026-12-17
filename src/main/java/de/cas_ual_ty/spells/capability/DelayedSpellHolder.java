package de.cas_ual_ty.spells.capability;

import com.google.common.collect.Lists;
import de.cas_ual_ty.spells.progression.SpellTree;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellTrees;
import de.cas_ual_ty.spells.registers.Spells;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.context.BuiltinVariables;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

import javax.annotation.Nullable;

public class DelayedSpellHolder implements INBTSerializable<ListTag>
{
    public Entity holder;
    private LinkedList<DelayedSpell> spells;
    private ListTag pendingNBT;

    public DelayedSpellHolder()
    {
        holder = null;
        spells = new LinkedList<>();
        pendingNBT = null;
    }

    public DelayedSpellHolder(Entity holder)
    {
        this();
        this.holder = holder;
    }

    public boolean hasActive()
    {
        return !spells.isEmpty();
    }

    public void initEntity(Entity entity)
    {
        if(this.holder == null)
        {
            this.holder = entity;
            if(pendingNBT != null)
            {
                ListTag tag = pendingNBT;
                pendingNBT = null;
                deserializeNBT(null, tag);
            }
        }
    }

    private void activate(DelayedSpell spell)
    {
        activate(spell, spell.activation, ctx -> {}, ctx -> {});
    }

    /** the main activation, ahead of time: removed by remove_delayed_spell with force_activate */
    private void activateForced(DelayedSpell spell)
    {
        activate(spell, spell.activation, ctx -> ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), BuiltinVariables.DELAY_FORCED.name, true), ctx -> {});
    }

    private void activate(DelayedSpell spell, String activation, Consumer<SpellContext> toContext, Consumer<SpellContext> fromContext)
    {
        SpellInstance s = spell.spell;
        if(s != null && !activation.isEmpty())
        {
            s.runDelayed(holder.level(), holder, activation, spell.getTime(), spell.capturedVariables, spell.uuid, ctx ->
            {
                ctx.setDelayedOwnerUuid(spell.ownerUuid);
                ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), BuiltinVariables.DELAY_FORCED.name, false);
                toContext.accept(ctx);
            }, fromContext);
        }
    }

    public void addDelayedSpell(SpellInstance spell, UUID uuid, String activation, int tickTime, Map<String, String> map, CompoundTag capturedVariables, @Nullable UUID ownerUuid)
    {
        spells.add(new DelayedSpell(spell, uuid, activation, tickTime, map, capturedVariables, ownerUuid));
    }

    public boolean hasDelayedSpell(UUID uuid)
    {
        return uuid != null && spells.stream().anyMatch(s -> uuid.equals(s.uuid));
    }

    public boolean removeDelayedSpell(UUID uuid, boolean forceActivate)
    {
        if(uuid == null)
        {
            return false;
        }

        LinkedList<DelayedSpell> theSpells = spells;
        spells = new LinkedList<>();
        boolean removed = false;

        for(DelayedSpell spell : theSpells)
        {
            if(!removed && uuid.equals(spell.uuid))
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

        return removed;
    }

    public void activateEvent(String event, Consumer<SpellContext> toContext, Consumer<SpellContext> fromContext)
    {
        activateEvent(event, spell -> true, toContext, fromContext);
    }

    /**
     * Like {@link #activateEvent(String, Consumer, Consumer)}, but only for delayed spells matching {@code filter}
     * (eg. only those started by a specific player).
     */
    public void activateEvent(String event, Predicate<DelayedSpell> filter, Consumer<SpellContext> toContext, Consumer<SpellContext> fromContext)
    {
        // iterates a copy: the real list stays complete and live during the runs, so a run can see (check_has_delayed_spell)
        // and remove (remove_delayed_spell) delayed spells - its own included, eg. an interrupted cast
        for(DelayedSpell spell : new LinkedList<>(spells))
        {
            String activation = spell.eventsMap.getOrDefault(event, null);
            // identity check (no equals override): skips spells an earlier run of this event removed
            if(activation != null && filter.test(spell) && spells.contains(spell))
            {
                activate(spell, activation, toContext, fromContext);
            }
        }
    }

    public void tick()
    {
        // same as activateEvent: iterates a copy, the real list stays live during the runs
        for(DelayedSpell spell : new LinkedList<>(spells))
        {
            if(spells.contains(spell) && spell.tick())
            {
                spells.remove(spell);
                activate(spell);
            }
        }
    }

    public Entity getHolder()
    {
        return holder;
    }

    @Override
    public ListTag serializeNBT(HolderLookup.Provider provider)
    {
        if(holder == null)
        {
            return pendingNBT != null ? pendingNBT : new ListTag();
        }

        Registry<Spell> spellRegistry = Spells.getRegistry(holder.level());
        ListTag tag = new ListTag();
        spells.stream().map(ds -> ds.serializeNBT(spellRegistry)).forEach(tag::add);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, ListTag nbt)
    {
        if(holder == null)
        {
            pendingNBT = nbt;
            return;
        }

        spells.clear();

        Registry<SpellTree> spellTreeRegistry = SpellTrees.getRegistry(holder.level());
        Registry<Spell> spellRegistry = Spells.getRegistry(holder.level());
        nbt.stream()
                .filter(t -> t instanceof CompoundTag)
                .map(t -> new DelayedSpell((CompoundTag) t, spellTreeRegistry, spellRegistry))
                .filter(s -> s.spell != null)
                .forEach(spells::add);
    }

    public static Optional<DelayedSpellHolder> getHolder(Entity entity)
    {
        DelayedSpellHolder holder = entity.getData(SpellsCapabilities.DELAYED_SPELL_HOLDER.get());
        holder.initEntity(entity);
        return Optional.of(holder);
    }

    public static void registerEvents(IEventBus modEventBus)
    {
        NeoForge.EVENT_BUS.addListener(DelayedSpellHolder::onDatapackSync);
    }

    private static void onDatapackSync(OnDatapackSyncEvent event)
    {
        // OnDatapackSyncEvent isn't scoped to a level or entity, so unlike SpellHolder/SpellProgressionHolder
        // (which only ever live on players, reachable via event.getRelevantPlayers()) we scan every entity in
        // every loaded level ourselves - this covers delayed spells attached to non-player entities too
        // (e.g. a Ghast's wind-up), which only ever get validated at chunk load otherwise.
        //
        // event.getPlayer() == null means this fired for a /reload, broadcast to everyone - the only
        // case this is for. A plain join has nothing to do with any other already-loaded entity's
        // delayed spells, so skip the whole-server scan entirely in that case.
        if(event.getPlayer() != null)
        {
            return;
        }

        for(ServerLevel level : event.getPlayerList().getServer().getAllLevels())
        {
            HolderLookup.Provider provider = level.registryAccess();

            Lists.newArrayList(level.getAllEntities()).forEach(entity ->
            {
                if(entity.hasData(SpellsCapabilities.DELAYED_SPELL_HOLDER.get()))
                {
                    getHolder(entity).ifPresent(holder ->
                            holder.deserializeNBT(provider, holder.serializeNBT(provider)));
                }
            });
        }
    }

    public static class DelayedSpell
    {
        public final SpellInstance spell;
        public final UUID uuid;
        public final String activation;
        public final int tickTime;
        public final Map<String, String> eventsMap;
        public final CompoundTag capturedVariables;
        /**
         * The player whose spell started this delayed spell (inherited through renewals), see
         * {@link SpellContext#getOriginPlayerUuid()}. {@code null} if unknown (saved before this was tracked).
         */
        @Nullable
        public final UUID ownerUuid;

        private int time;

        public DelayedSpell(SpellInstance spell, UUID uuid, String activation, int tickTime, Map<String, String> eventsMap, CompoundTag capturedVariables, @Nullable UUID ownerUuid)
        {
            this.spell = spell;
            this.uuid = uuid;
            this.activation = activation;
            this.tickTime = tickTime;
            this.eventsMap = eventsMap;
            this.capturedVariables = capturedVariables;
            this.ownerUuid = ownerUuid;
            time = 0;
        }

        /**
         * Whether an event about {@code player} (eg. {@code owner_left_dimension}) concerns this delayed spell.
         * Delayed spells without a known owner react to every player, like before owners were tracked.
         */
        public boolean isOwnedBy(UUID player)
        {
            return ownerUuid == null || ownerUuid.equals(player);
        }

        public DelayedSpell(CompoundTag tag, Registry<SpellTree> spellTreeRegistry, Registry<Spell> spellRegistry)
        {
            spell = SpellInstance.fromNbt(tag, spellTreeRegistry, spellRegistry);

            if(tag.hasUUID("uuid"))
            {
                uuid = tag.getUUID("uuid");
            }
            else
            {
                uuid = null;
            }

            activation = tag.getString("activation");
            tickTime = tag.getInt("maxTime");
            eventsMap = new HashMap<>();
            CompoundTag map = tag.getCompound("map");
            for(String key : map.getAllKeys())
            {
                eventsMap.put(key, map.getString(key));
            }
            capturedVariables = tag.getCompound("captured_variables");
            ownerUuid = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
            time = tag.getInt("time");
        }

        public boolean tick()
        {
            if(spell == null)
            {
                return true;
            }
            if(!spell.getSpell().isBound())
            {
                return false;
            }
            return ++time >= tickTime;
        }

        public int getTime()
        {
            return time;
        }

        public CompoundTag serializeNBT(Registry<Spell> spellRegistry)
        {
            CompoundTag tag = new CompoundTag();
            spell.toNbt(tag, spellRegistry);

            if(uuid != null)
            {
                tag.putUUID("uuid", uuid);
            }

            tag.putString("activation", activation);
            tag.putInt("maxTime", tickTime);

            CompoundTag map = new CompoundTag();
            eventsMap.forEach(map::putString);
            tag.put("map", map);
            tag.put("captured_variables", capturedVariables);

            if(ownerUuid != null)
            {
                tag.putUUID("owner", ownerUuid);
            }

            tag.putInt("time", time);
            return tag;
        }
    }
}
