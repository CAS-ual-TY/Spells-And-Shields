package de.cas_ual_ty.spells.registers;

import de.cas_ual_ty.spells.requirement.*;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static de.cas_ual_ty.spells.SpellsAndShields.MOD_ID;

public class RequirementTypes
{
    public static final ResourceKey<Registry<RequirementType<?>>> REGISTRY_KEY = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(MOD_ID, "requirements"));
    private static final DeferredRegister<RequirementType<?>> DEFERRED_REGISTER = DeferredRegister.create(REGISTRY_KEY, MOD_ID);
    public static final Registry<RequirementType<?>> REGISTRY = DEFERRED_REGISTER.makeRegistry(builder -> builder.maxId(256));
    
    public static final DeferredHolder<RequirementType<?>, RequirementType<WrappedRequirement>> WRAPPED = DEFERRED_REGISTER.register("client_wrap", () -> new RequirementType<>(WrappedRequirement::new, (type) -> WrappedRequirement.CODEC));
    public static final DeferredHolder<RequirementType<?>, RequirementType<BookshelvesRequirement>> BOOKSHELVES = DEFERRED_REGISTER.register("bookshelves", () -> new RequirementType<>(BookshelvesRequirement::new, BookshelvesRequirement::makeCodec));
    public static final DeferredHolder<RequirementType<?>, RequirementType<AdvancementRequirement>> ADVANCEMENT = DEFERRED_REGISTER.register("advancement", () -> new RequirementType<>(AdvancementRequirement::new, AdvancementRequirement::makeCodec));
    public static final DeferredHolder<RequirementType<?>, RequirementType<ItemRequirement>> ITEM = DEFERRED_REGISTER.register("item", () -> new RequirementType<>(ItemRequirement::new, ItemRequirement::makeCodec));
    public static final DeferredHolder<RequirementType<?>, RequirementType<ConfigRequirement>> CONFIG = DEFERRED_REGISTER.register("config", () -> new RequirementType<>(ConfigRequirement::new, ConfigRequirement::makeCodec));
    public static final DeferredHolder<RequirementType<?>, RequirementType<DebugRequirement>> DEBUG = DEFERRED_REGISTER.register("debug", () -> new RequirementType<>(DebugRequirement::new, DebugRequirement::makeCodec));
    public static final DeferredHolder<RequirementType<?>, RequirementType<MinRequirement>> MIN = DEFERRED_REGISTER.register("min", () -> new RequirementType<>(MinRequirement::new, MinRequirement::makeCodec));
    public static final DeferredHolder<RequirementType<?>, RequirementType<MaxRequirement>> MAX = DEFERRED_REGISTER.register("max", () -> new RequirementType<>(MaxRequirement::new, MaxRequirement::makeCodec));
    public static final DeferredHolder<RequirementType<?>, RequirementType<LearnedRequirement>> LEARNED = DEFERRED_REGISTER.register("learned", () -> new RequirementType<>(LearnedRequirement::new, LearnedRequirement::makeCodec));
    public static final DeferredHolder<RequirementType<?>, RequirementType<TeamRequirement>> TEAM = DEFERRED_REGISTER.register("team", () -> new RequirementType<>(TeamRequirement::new, TeamRequirement::makeCodec));
    public static final DeferredHolder<RequirementType<?>, RequirementType<TeamSizeRequirement>> TEAM_SIZE = DEFERRED_REGISTER.register("team_size", () -> new RequirementType<>(TeamSizeRequirement::new, TeamSizeRequirement::makeCodec));
    public static final DeferredHolder<RequirementType<?>, RequirementType<TeamColorRequirement>> TEAM_COLOR = DEFERRED_REGISTER.register("team_color", () -> new RequirementType<>(TeamColorRequirement::new, TeamColorRequirement::makeCodec));
    public static final DeferredHolder<RequirementType<?>, RequirementType<ProgressRequirement>> PROGRESS = DEFERRED_REGISTER.register("progress", () -> new RequirementType<>(ProgressRequirement::new, ProgressRequirement::makeCodec));
    
    public static void register(IEventBus modEventBus)
    {
        DEFERRED_REGISTER.register(modEventBus);
    }
}
