package de.cas_ual_ty.spells.registers;

import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.progression.FullSpellNodeId;
import de.cas_ual_ty.spells.progression.SpellTree;
import de.cas_ual_ty.spells.requirement.*;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.icon.DefaultSpellIcon;
import de.cas_ual_ty.spells.spell.icon.LayeredSpellIcon;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

import java.util.List;
import java.util.function.Function;

import static de.cas_ual_ty.spells.SpellsAndShields.MOD_ID;

public class SpellTrees
{
    public static final ResourceKey<Registry<SpellTree>> REGISTRY_KEY = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(MOD_ID, "spell_trees"));

    public static Registry<SpellTree> getRegistry(LevelAccessor level)
    {
        return getRegistry(level.registryAccess());
    }

    public static Registry<SpellTree> getRegistry(RegistryAccess access)
    {
        return access.registryOrThrow(REGISTRY_KEY);
    }

    public static final String KEY_NETHER = "spell_tree." + SpellsAndShields.MOD_ID + ".nether";
    public static final String KEY_OCEAN = "spell_tree." + SpellsAndShields.MOD_ID + ".ocean";
    public static final String KEY_MINING = "spell_tree." + SpellsAndShields.MOD_ID + ".mining";
    public static final String KEY_MOVEMENT = "spell_tree." + SpellsAndShields.MOD_ID + ".movement";
    public static final String KEY_END = "spell_tree." + SpellsAndShields.MOD_ID + ".end";
    public static final String KEY_RAINBOW_TEST = "spell_tree." + SpellsAndShields.MOD_ID + ".rainbow_test";
    public static final String KEY_TUTORIAL = "spell_tree." + SpellsAndShields.MOD_ID + ".tutorial";

    public static void register(IEventBus modEventBus)
    {
        modEventBus.addListener(SpellTrees::newDataPackRegistry);
    }

    private static void newDataPackRegistry(DataPackRegistryEvent.NewRegistry event)
    {
        event.dataPackRegistry(REGISTRY_KEY, SpellsCodecs.SPELL_TREE_CONTENTS, SpellsCodecs.SPELL_TREE_SYNC);
    }

    /**
     * Test tree for the rainbow test spells: two roots with one child each. Only visible with debug mode on.
     */
    public static SpellTree rainbowTestTree(Function<ResourceLocation, Holder<Spell>> spellGetter)
    {
        return SpellTree.builder(Component.translatable(KEY_RAINBOW_TEST))
                .icon(DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(MOD_ID, "textures/spell/rainbow.png")))
                .treeHiddenRequirements(config(), debug())
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "rainbow_test_ar"))).levelCost(0)
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "rainbow_test_aa"))).levelCost(0)
                .leaf()
                .leaf()
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "rainbow_test_rr"))).levelCost(0)
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "rainbow_test_ra"))).levelCost(0)
                .leaf()
                .leaf()
                .finish();
    }

    /**
     * The spells of the wiki tutorials, one root node per lesson. Debug only, like the rainbow test tree.
     */
    public static SpellTree tutorialTree(Function<ResourceLocation, Holder<Spell>> spellGetter)
    {
        return SpellTree.builder(Component.translatable(KEY_TUTORIAL))
                .icon(DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/mob_effect/speed.png")))
                .treeHiddenRequirements(config(), debug())
                // lesson 1
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "tutorial_swift_step"))).levelCost(0)
                .leaf()
                // lesson 2: the base spell, and a stronger version of it as child node, made with overrides
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "tutorial_tunable_step"))).levelCost(0)
                .add(ResourceLocation.fromNamespaceAndPath(MOD_ID, "tutorial_tunable_step_2"), spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "tutorial_tunable_step"))).levelCost(0)
                .overrides(o -> o.setTitle(Component.literal("Swift Step II")))
                .manaCost(6)
                .addParameter(new CtxVar<>(CtxVarTypes.INT.get(), "duration", 300))
                .addParameter(new CtxVar<>(CtxVarTypes.INT.get(), "amplifier", 1))
                .leaf()
                .leaf()
                // lesson 3
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "tutorial_mana_strike"))).levelCost(0)
                .leaf()
                // lesson 4
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "tutorial_magic_bolt"))).levelCost(0)
                .leaf()
                // lesson 5
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "tutorial_frost_aura"))).levelCost(0)
                .leaf()
                // lesson 6
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "tutorial_long_shot"))).levelCost(0)
                .leaf()
                // lesson 7
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "tutorial_function_strike"))).levelCost(0)
                .leaf()
                // lesson 8
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "tutorial_polished_bolt"))).levelCost(0)
                .leaf()
                // lesson 9
                .add(spellGetter.apply(ResourceLocation.fromNamespaceAndPath(MOD_ID, "tutorial_charged_bolt"))).levelCost(0)
                .leaf()
                .finish();
    }

    public static SpellTree fireTree(Function<ResourceLocation, Holder<Spell>> spellGetter)
    {
        return SpellTree.builder(Component.translatable(KEY_NETHER))
                .icon(DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/mob_effect/fire_resistance.png")))
                .treeHiddenRequirements(config())
                .add(spellGetter.apply(Spells.FIRE_BALL)).levelCost(15).learnRequirements(bookshelves(28))
                .add(Spells.FIRE_BALL_MASTER, spellGetter.apply(Spells.FIRE_BALL)).levelCost(30).learnRequirements(bookshelves(30), progress(Spells.PROGRESS_FIRE_BALL_HITS, Spells.FIRE_BALL_MASTER_HITS))
                .overrides(o -> o.setTitle(Component.translatable(Spells.KEY_FIRE_BALL_MASTER)))
                // first layer is drawn on top
                .overrideIcon(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(MOD_ID, "textures/spell/overlay/tier_crown.png")), DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(MOD_ID, "textures/spell/fire_ball.png")))))
                .manaCost(7)
                .addParameter(new CtxVar<>(CtxVarTypes.DOUBLE.get(), "damage", 7D))
                .addParameter(new CtxVar<>(CtxVarTypes.INT.get(), "fire_seconds", 4))
                .addParameter(new CtxVar<>(CtxVarTypes.INT.get(), "master_hits", 0))
                .leaf()
                .add(spellGetter.apply(Spells.TOGGLE_LAVA_WALKER)).levelCost(20).learnRequirements(bookshelves(19))
                .add(spellGetter.apply(Spells.TOGGLE_FIRE_RESISTANCE)).levelCost(30).learnRequirements(bookshelves(30))
                .leaf()
                .add(spellGetter.apply(Spells.DRAIN_FLAME)).levelCost(20).learnRequirements(bookshelves(20))
                .leaf()
                .leaf()
                .add(spellGetter.apply(Spells.GHAST)).levelCost(10).learnRequirements(bookshelves(20), item(Items.GHAST_TEAR, 1, true))
                .add(spellGetter.apply(Spells.FLAMETHROWER)).levelCost(20).learnRequirements(bookshelves(24))
                .add(spellGetter.apply(Spells.MAGMA_ARMOR)).levelCost(25).learnRequirements(bookshelves(26))
                .leaf()
                .add(spellGetter.apply(Spells.SUMMON_BLAZE)).levelCost(25).learnRequirements(bookshelves(24))
                .leaf()
                .leaf()
                .finish();
    }

    public static SpellTree waterTree(Function<ResourceLocation, Holder<Spell>> spellGetter)
    {
        return SpellTree.builder(Component.translatable(KEY_OCEAN))
                .icon(DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/mob_effect/dolphins_grace.png")))
                .treeHiddenRequirements(config())
                .add(spellGetter.apply(Spells.TOGGLE_WATER_BREATHING)).levelCost(10)
                .add(spellGetter.apply(Spells.TOGGLE_REGENERATION)).levelCost(20).learnRequirements(bookshelves(20))
                .add(spellGetter.apply(Spells.GROWTH)).levelCost(20).learnRequirements(bookshelves(20))
                .add(spellGetter.apply(Spells.SUMMON_GUARDIAN)).levelCost(30).learnRequirements(bookshelves(28))
                .leaf()
                .add(spellGetter.apply(Spells.SUMMON_ANIMAL)).levelCost(20).learnRequirements(bookshelves(20))
                .leaf()
                .leaf()
                .add(spellGetter.apply(Spells.PERMANENT_AQUA_RESISTANCE)).levelCost(20).learnRequirements(bookshelves(20))
                .leaf()
                .leaf()
                .add(spellGetter.apply(Spells.WATER_LEAP)).levelCost(5).learnRequirements(bookshelves(10))
                .add(spellGetter.apply(Spells.TOGGLE_DOLPHINS_GRACE)).levelCost(30).learnRequirements(bookshelves(30))
                .leaf()
                .add(spellGetter.apply(Spells.TOGGLE_FROST_WALKER)).levelCost(10).learnRequirements(bookshelves(14))
                .leaf()
                .leaf()
                .add(spellGetter.apply(Spells.WATER_WHIP)).levelCost(10).learnRequirements(bookshelves(10))
                .add(spellGetter.apply(Spells.POTION_SHOT)).levelCost(10).learnRequirements(bookshelves(10))
                .add(spellGetter.apply(Spells.ICE_SPIKE)).levelCost(15).learnRequirements(bookshelves(16))
                .leaf()
                .leaf()
                .leaf()
                .add(spellGetter.apply(Spells.LIGHTNING_STRIKE)).levelCost(25).learnRequirements(bookshelves(24), advancement("adventure/lightning_rod_with_villager_no_fire"))
                .leaf()
                .add(spellGetter.apply(Spells.TIDAL_WAVE)).levelCost(20).learnRequirements(bookshelves(22))
                .leaf()
                .finish();
    }

    public static SpellTree earthTree(Function<ResourceLocation, Holder<Spell>> spellGetter)
    {
        return SpellTree.builder(Component.translatable(KEY_MINING))
                .icon(DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/mob_effect/haste.png")))
                .treeHiddenRequirements(config())
                .add(spellGetter.apply(Spells.STONE_GRIP)).levelCost(5).learnRequirements(bookshelves(8))
                .add(spellGetter.apply(Spells.SILENCE_TARGET)).levelCost(25).learnRequirements(bookshelves(26))
                .add(spellGetter.apply(Spells.TOGGLE_MAGIC_IMMUNE)).levelCost(25).learnRequirements(bookshelves(26))
                .leaf()
                .add(spellGetter.apply(Spells.PETRIFY)).levelCost(30).learnRequirements(bookshelves(28))
                .leaf()
                .leaf()
                .add(spellGetter.apply(Spells.INSTANT_MINE)).levelCost(15).learnRequirements(bookshelves(18))
                .add(spellGetter.apply(Spells.TOGGLE_HASTE)).levelCost(25).learnRequirements(bookshelves(24))
                .add(spellGetter.apply(Spells.VEIN_MINE)).levelCost(20).learnRequirements(bookshelves(22))
                .leaf()
                .leaf()
                .leaf()
                .add(spellGetter.apply(Spells.SPIT_METAL)).levelCost(10).learnRequirements(bookshelves(12))
                .add(spellGetter.apply(Spells.TREMOR)).levelCost(15).learnRequirements(bookshelves(16))
                .add(spellGetter.apply(Spells.MAGNETISM)).levelCost(20).learnRequirements(bookshelves(20))
                .leaf()
                .leaf()
                .add(spellGetter.apply(Spells.EVOKER_FANGS)).levelCost(20).learnRequirements(bookshelves(20))
                .leaf()
                .leaf()
                .add(spellGetter.apply(Spells.BLAST_SMELT)).levelCost(25).learnRequirements(bookshelves(24))
                .leaf()
                .leaf()
                .finish();
    }

    public static SpellTree airTree(Function<ResourceLocation, Holder<Spell>> spellGetter)
    {
        return SpellTree.builder(Component.translatable(KEY_MOVEMENT))
                .icon(DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/mob_effect/jump_boost.png")))
                .treeHiddenRequirements(config())
                .add(spellGetter.apply(Spells.TOGGLE_JUMP_BOOST)).levelCost(15).learnRequirements(bookshelves(12))
                .add(spellGetter.apply(Spells.LEAP)).levelCost(10).learnRequirements(bookshelves(14))
                .add(spellGetter.apply(Spells.JUMP)).levelCost(14).learnRequirements(bookshelves(14))
                .add(spellGetter.apply(Spells.POCKET_ROCKET)).levelCost(25).learnRequirements(bookshelves(20))
                .add(spellGetter.apply(Spells.TOGGLE_FLIGHT)).levelCost(30).learnRequirements(bookshelves(30))
                .leaf()
                .leaf()
                .leaf()
                .leaf()
                .add(spellGetter.apply(Spells.TOGGLE_SPEED)).levelCost(20).learnRequirements(bookshelves(20))
                .leaf()
                .leaf()
                // own roots: no Jump Boost needed first
                .add(spellGetter.apply(Spells.MANA_SOLES)).levelCost(15).learnRequirements(bookshelves(12))
                .add(spellGetter.apply(Spells.TOGGLE_SLOW_FALLING)).levelCost(15).learnRequirements(bookshelves(16))
                .leaf()
                .leaf()
                .add(spellGetter.apply(Spells.BLOW_ARROW)).levelCost(10).learnRequirements(bookshelves(16))
                .add(spellGetter.apply(Spells.MAGIC_MISSILE)).levelCost(20).learnRequirements(bookshelves(20))
                .leaf()
                .add(spellGetter.apply(Spells.PRESSURIZE)).levelCost(20).learnRequirements(bookshelves(18))
                .add(spellGetter.apply(Spells.WIND_BLAST)).levelCost(25).learnRequirements(bookshelves(22))
                .leaf()
                .leaf()
                .leaf()
                .finish();
    }

    public static SpellTree enderTree(Function<ResourceLocation, Holder<Spell>> spellGetter)
    {
        return SpellTree.builder(Component.translatable(KEY_END))
                .icon(DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "textures/spell/teleport.png")))
                .treeHiddenRequirements(advancement("end/root"), config())
                .add(spellGetter.apply(Spells.RANDOM_TELEPORT)).levelCost(20).learnRequirements(bookshelves(28))
                .add(spellGetter.apply(Spells.FORCED_TELEPORT)).levelCost(30).learnRequirements(bookshelves(28))
                .leaf()
                .add(spellGetter.apply(Spells.TELEPORT)).levelCost(30).learnRequirements(bookshelves(28), advancement("end/respawn_dragon"))
                .add(spellGetter.apply(Spells.ENDER_ARMY)).levelCost(50).learnRequirements(bookshelves(30), item(Items.DRAGON_EGG, 1, false))
                .finish();
    }

    public static Requirement bookshelves(int bookshelves)
    {
        return new BookshelvesRequirement(RequirementTypes.BOOKSHELVES.get(), bookshelves);
    }

    public static Requirement advancement(String advancementRL)
    {
        return new AdvancementRequirement(RequirementTypes.ADVANCEMENT.get(), ResourceLocation.withDefaultNamespace(advancementRL));
    }

    public static Requirement progress(ResourceLocation progress, int amount)
    {
        return new ProgressRequirement(RequirementTypes.PROGRESS.get(), progress, amount);
    }

    public static Requirement item(Item item, int count, boolean consume)
    {
        return new ItemRequirement(RequirementTypes.ITEM.get(), new ItemStack(item, count), consume);
    }

    public static Requirement min(int minimum, Requirement... list)
    {
        return new MinRequirement(RequirementTypes.MIN.get(), List.of(list), minimum);
    }

    public static Requirement any(Requirement... list)
    {
        return min(1, list);
    }

    public static Requirement all(Requirement... list)
    {
        return min(list.length, list);
    }

    public static Requirement max(int maximum, Requirement... list)
    {
        return new MaxRequirement(RequirementTypes.MAX.get(), List.of(list), maximum);
    }

    public static Requirement none(Requirement... list)
    {
        return max(0, list);
    }

    public static Requirement not(Requirement... list)
    {
        return none(list);
    }

    public static Requirement learned(ResourceLocation spellTree, ResourceLocation nodeId)
    {
        return new LearnedRequirement(RequirementTypes.LEARNED.get(), new FullSpellNodeId(spellTree, nodeId));
    }

    public static Requirement config()
    {
        return new ConfigRequirement(RequirementTypes.CONFIG.get());
    }

    public static Requirement debug()
    {
        return new DebugRequirement(RequirementTypes.DEBUG.get());
    }
}
