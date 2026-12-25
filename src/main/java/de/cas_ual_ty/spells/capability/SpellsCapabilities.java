package de.cas_ual_ty.spells.capability;

import com.google.common.collect.Lists;
import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.SpellsConfig;
import de.cas_ual_ty.spells.progression.FullSpellNodeId;
import de.cas_ual_ty.spells.progression.SpellStatus;
import de.cas_ual_ty.spells.spell.context.BuiltinEvents;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.function.Supplier;

public class SpellsCapabilities
{
    static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SpellsAndShields.MOD_ID);

    public static final Supplier<AttachmentType<ManaHolder>> MANA_HOLDER =
            ATTACHMENT_TYPES.register("mana_holder", () -> AttachmentType.serializable((Supplier<ManaHolder>) ManaHolder::new).build());

    public static final Supplier<AttachmentType<SpellHolder>> SPELL_HOLDER =
            ATTACHMENT_TYPES.register("spell_holder", () -> AttachmentType.serializable((Supplier<SpellHolder>) SpellHolder::new).build());

    public static final Supplier<AttachmentType<SpellProgressionHolder>> SPELL_PROGRESSION_HOLDER =
            ATTACHMENT_TYPES.register("spell_progression_holder", () -> AttachmentType.serializable((Supplier<SpellProgressionHolder>) SpellProgressionHolder::new).build());

    public static final Supplier<AttachmentType<ExtraTagHolder>> EXTRA_TAG_HOLDER =
            ATTACHMENT_TYPES.register("extra_tag_holder", () -> AttachmentType.serializable((Supplier<ExtraTagHolder>) ExtraTagHolder::new).build());

    public static final Supplier<AttachmentType<ProgressHolder>> PROGRESS_HOLDER =
            ATTACHMENT_TYPES.register("progress_holder", () -> AttachmentType.serializable((Supplier<ProgressHolder>) ProgressHolder::new).build());

    public static final Supplier<AttachmentType<DelayedSpellHolder>> DELAYED_SPELL_HOLDER =
            ATTACHMENT_TYPES.register("delayed_spell_holder", () -> AttachmentType.serializable((Supplier<DelayedSpellHolder>) DelayedSpellHolder::new).build());

    // world attachments: delayed spells on positions, stored on the chunk containing them
    public static final Supplier<AttachmentType<ChunkDelayedSpellHolder>> CHUNK_DELAYED_SPELL_HOLDER =
            ATTACHMENT_TYPES.register("chunk_delayed_spell_holder", () -> AttachmentType.serializable((Supplier<ChunkDelayedSpellHolder>) ChunkDelayedSpellHolder::new).build());

    public static final Supplier<AttachmentType<ParticleEmitterHolder>> PARTICLE_EMITTER_HOLDER =
            ATTACHMENT_TYPES.register("particle_emitter_holder", () -> AttachmentType.serializable((Supplier<ParticleEmitterHolder>) ParticleEmitterHolder::new).build());

    private static void playerClone(PlayerEvent.Clone event)
    {
        HolderLookup.Provider provider = event.getEntity().level().registryAccess();

        // progress counters are kept, unless reset on death by config
        if(event.getOriginal().hasData(PROGRESS_HOLDER.get()) && (!event.isWasDeath() || !SpellsConfig.RESET_PROGRESS_ON_DEATH.get()))
        {
            ProgressHolder.getHolder(event.getEntity()).ifPresent(current ->
                    ProgressHolder.getHolder(event.getOriginal()).ifPresent(original ->
                            current.deserializeNBT(provider, original.serializeNBT(provider))));
        }
        if(!event.isWasDeath())
        {
            // leaving the End: vanilla does not copy attribute modifiers to the new player, so equipped spells are
            // ended properly on the old player and started again on the new one, see below
            float health = event.getOriginal().getHealth();
            SpellHolder.getSpellHolder(event.getOriginal()).ifPresent(original -> original.activateAll(BuiltinEvents.ON_UNEQUIP.event));

            SpellProgressionHolder.getSpellProgressionHolder(event.getEntity()).ifPresent(current ->
                    SpellProgressionHolder.getSpellProgressionHolder(event.getOriginal()).ifPresent(original ->
                            current.deserializeNBT(provider, original.serializeNBT(provider))));

            ManaHolder.getManaHolder(event.getEntity()).ifPresent(current ->
            {
                ManaHolder.getManaHolder(event.getOriginal()).ifPresent(original ->
                        current.deserializeNBT(provider, original.serializeNBT(provider)));
                current.sendSync();
            });

            SpellHolder.getSpellHolder(event.getEntity()).ifPresent(current ->
            {
                SpellHolder.getSpellHolder(event.getOriginal()).ifPresent(original ->
                        current.deserializeNBT(provider, original.serializeNBT(provider)));
                current.sendSync();
            });

            ExtraTagHolder.getHolder(event.getEntity()).ifPresent(current ->
                    ExtraTagHolder.getHolder(event.getOriginal()).ifPresent(original ->
                            current.deserializeNBT(provider, original.serializeNBT(provider))));

            DelayedSpellHolder.getHolder(event.getEntity()).ifPresent(current ->
                    DelayedSpellHolder.getHolder(event.getOriginal()).ifPresent(original ->
                            current.deserializeNBT(provider, original.serializeNBT(provider))));

            ParticleEmitterHolder.getHolder(event.getEntity()).ifPresent(current ->
                    ParticleEmitterHolder.getHolder(event.getOriginal()).ifPresent(original ->
                            current.deserializeNBT(provider, original.serializeNBT(provider))));

            // after everything is copied: the delayed spells copied above must not replace the ones started here
            SpellHolder.getSpellHolder(event.getEntity()).ifPresent(current -> current.activateAll(BuiltinEvents.ON_EQUIP.event));
            // vanilla copied the health before max health bonuses were back, which cut it down
            event.getEntity().setHealth(health);
        }
        else
        {
            SpellProgressionHolder.getSpellProgressionHolder(event.getEntity()).ifPresent(current ->
            {
                SpellProgressionHolder.getSpellProgressionHolder(event.getOriginal()).ifPresent(original ->
                        current.deserializeNBT(provider, original.serializeNBT(provider)));

                if(SpellsConfig.FORGET_SPELLS_ON_DEATH.get())
                {
                    for(FullSpellNodeId key : current.getProgression().keySet())
                    {
                        if(current.getSpellStatus(key) == SpellStatus.LEARNED)
                        {
                            current.setSpellStatus(key, SpellStatus.FORGOTTEN);
                        }
                    }
                }
            });

            ManaHolder.getManaHolder(event.getEntity()).ifPresent(manaHolder ->
            {
                if(SpellsConfig.RESPAWN_WITH_FULL_MANA.get())
                {
                    manaHolder.replenish(manaHolder.getMaxMana());
                }
                manaHolder.sendSync();
            });

            if(!SpellsConfig.CLEAR_SLOTS_ON_DEATH.get() && !SpellsConfig.FORGET_SPELLS_ON_DEATH.get())
            {
                SpellHolder.getSpellHolder(event.getEntity()).ifPresent(current ->
                {
                    SpellHolder.getSpellHolder(event.getOriginal()).ifPresent(original ->
                            current.deserializeNBT(provider, original.serializeNBT(provider)));
                    // a lock belongs to something going on (eg. a cast) that died with the player
                    current.resetLocks();
                    current.sendSync();
                    current.activateAll(BuiltinEvents.ON_EQUIP.event);
                });
            }
        }
    }

    private static void playerLoggedIn(PlayerEvent.PlayerLoggedInEvent event)
    {
        if(event.getEntity() instanceof ServerPlayer player)
        {
            ManaHolder.getManaHolder(player).ifPresent(ManaHolder::sendSync);
            SpellHolder.getSpellHolder(player).ifPresent(SpellHolder::sendSync);
            ProgressHolder.sendSync(player);
        }
    }

    private static void playerRespawn(PlayerEvent.PlayerRespawnEvent event)
    {
        if(event.getEntity() instanceof ServerPlayer player)
        {
            ManaHolder.getManaHolder(player).ifPresent(ManaHolder::sendSync);
            SpellHolder.getSpellHolder(player).ifPresent(SpellHolder::sendSync);
            ProgressHolder.sendSync(player);
        }
    }

    private static void playerChangedDimensions(PlayerEvent.PlayerChangedDimensionEvent event)
    {
        if(event.getEntity() instanceof ServerPlayer player)
        {
            ManaHolder.getManaHolder(player).ifPresent(ManaHolder::sendSync);
            SpellHolder.getSpellHolder(player).ifPresent(SpellHolder::sendSync);
            ProgressHolder.sendSync(player);
        }
    }

    private static void startTracking(PlayerEvent.StartTracking event)
    {
        if(event.getEntity() instanceof ServerPlayer serverPlayer)
        {
            if(event.getTarget().hasData(PARTICLE_EMITTER_HOLDER.get()))
            {
                ParticleEmitterHolder.getHolder(event.getTarget()).filter(ParticleEmitterHolder::hasActive).ifPresent(h ->
                        PacketDistributor.sendToPlayer(serverPlayer, h.makeSyncMessage()));
            }

            if(event.getTarget() instanceof LivingEntity livingEntity)
            {
                ManaHolder.getManaHolder(livingEntity).ifPresent(manaHolder ->
                        PacketDistributor.sendToPlayer(serverPlayer, manaHolder.makeSyncMessage()));

                if(livingEntity instanceof Player target)
                {
                    SpellHolder.getSpellHolder(target).ifPresent(spellHolder ->
                            PacketDistributor.sendToPlayer(serverPlayer, spellHolder.makeSyncMessage()));
                }
            }
        }
    }

    private static void levelTick(LevelTickEvent.Post event)
    {
        if(event.getLevel() instanceof ServerLevel level)
        {
            List<Entity> entities = Lists.newArrayList(level.getAllEntities());
            for(Entity e : entities)
            {
                if(e.hasData(DELAYED_SPELL_HOLDER.get()))
                {
                    DelayedSpellHolder.getHolder(e).ifPresent(DelayedSpellHolder::tick);
                }
                if(e.hasData(PARTICLE_EMITTER_HOLDER.get()))
                {
                    ParticleEmitterHolder.getHolder(e).ifPresent(h -> h.tick(false));
                }
            }
        }
    }

    private static void playerTick(PlayerTickEvent.Post event)
    {
        if(!event.getEntity().level().isClientSide)
        {
            ManaHolder.getManaHolder(event.getEntity()).ifPresent(ManaHolder::tick);
        }

        // cooldowns tick down independently on client and server - only explicit changes (not
        // the regular per-tick decrement) get synced, see SpellHolder.setCooldown
        SpellHolder.getSpellHolder(event.getEntity()).ifPresent(SpellHolder::tickCooldowns);
    }

    public static void registerEvents(IEventBus modEventBus)
    {
        ATTACHMENT_TYPES.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(SpellsCapabilities::playerClone);
        NeoForge.EVENT_BUS.addListener(SpellsCapabilities::playerLoggedIn);
        NeoForge.EVENT_BUS.addListener(SpellsCapabilities::playerRespawn);
        NeoForge.EVENT_BUS.addListener(SpellsCapabilities::playerChangedDimensions);
        NeoForge.EVENT_BUS.addListener(SpellsCapabilities::startTracking);
        NeoForge.EVENT_BUS.addListener(SpellsCapabilities::levelTick);
        NeoForge.EVENT_BUS.addListener(SpellsCapabilities::playerTick);
    }
}
