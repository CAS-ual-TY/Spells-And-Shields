package de.cas_ual_ty.spells;

import com.google.common.collect.ImmutableList;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class SpellsConfig
{
    public static final ModConfigSpec GENERAL_SPEC;
    
    public static final ModConfigSpec.BooleanValue RESPAWN_WITH_FULL_MANA;
    public static final ModConfigSpec.BooleanValue CLEAR_SLOTS_ON_DEATH;
    public static final ModConfigSpec.BooleanValue FORGET_SPELLS_ON_DEATH;
    public static final ModConfigSpec.BooleanValue RESET_PROGRESS_ON_DEATH;
    
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ENCHANTING_TABLE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PROGRESSION_BLOCK;
    
    public static final ModConfigSpec.BooleanValue DEBUG_SPELLS;
    public static final ModConfigSpec.BooleanValue DEBUG_SPELL_TREES;
    public static final ModConfigSpec.BooleanValue DEBUG_ENCHANTING_TABLE;
    public static final ModConfigSpec.IntValue ACTION_JUMP_LIMIT;
    public static final ModConfigSpec.IntValue FUNCTION_NEST_LIMIT;
    
    public static final ModConfigSpec.BooleanValue GLOBAL_ITEM_COSTS;
    public static final ModConfigSpec.BooleanValue GLOBAL_TERRAIN_DAMAGE;
    public static final ModConfigSpec.BooleanValue GLOBAL_PVP;
    public static final ModConfigSpec.BooleanValue SPELL_TREES;
    
    static
    {
        ModConfigSpec.Builder configBuilder = new ModConfigSpec.Builder();
        
        configBuilder.comment("Settings related to when a player dies.").push("onDeath");
        RESPAWN_WITH_FULL_MANA = configBuilder
                .comment("Players respawn with their mana bar filled (true) or empty (false).")
                .define("respawnWithFullMana", false);
        CLEAR_SLOTS_ON_DEATH = configBuilder
                .comment("Clear a player's spell slots on death (true) or not (false). If forgetSpellsOnDeath is set to true, this always behaves as if it was also set to true.")
                .define("clearSlots", true);
        FORGET_SPELLS_ON_DEATH = configBuilder
                .comment("Make a player forget all learned spells on death (true) or not (false). Forgotten spells are still visible in spell trees but must be relearned before you can equip them.")
                .define("forgetSpells", true);
        RESET_PROGRESS_ON_DEATH = configBuilder
                .comment("Reset all progress counters of a player on death (true) or keep them (false). Progress counters are counted by spells and checked by the progress requirement to learn spells.")
                .define("resetProgress", false);
        configBuilder.pop();
        
        configBuilder.push("misc");
        ENCHANTING_TABLE = configBuilder
                .comment("Resource location of the enchanting table. Some mods could change that. These are the blocks that already have some sort of GUI where the spell progression button is injected.")
                .defineList("enchantingTables", ImmutableList.of("minecraft:enchanting_table", "quark:matrix_enchanter", "easymagic:minecraft/enchanting_table"), s -> true);
        PROGRESSION_BLOCK = configBuilder
                .comment("For modpack authors. Resource location of blocks that do not have a GUI but should be changed to open the spell progression GUI on right click. Any other functionality derived from right-clicking the block is cancelled.")
                .defineList("altProgressionBlocks", ImmutableList.of(), s -> true);
        configBuilder.pop();
        
        configBuilder.comment("Settings relevant for data pack creators.").push("technical");
        DEBUG_SPELLS = configBuilder
                .comment("Debug spells on use. For data pack creators.")
                .define("debugSpells", false);
        DEBUG_SPELL_TREES = configBuilder
                .comment("Shows spell trees that have the \"spells_and_shields:debug\" requirement, eg. the built-in Rainbow Test tree. For data pack creators.")
                .define("debugSpellTrees", false);
        DEBUG_ENCHANTING_TABLE = configBuilder
                .comment("Prints the last right-clicked block when opening a menu to allow easy obtaining of the IDs of modded enchanting tables.")
                .define("debugEnchantingTable", false);
        ACTION_JUMP_LIMIT = configBuilder
                .comment("Hard limit of jumps by spell actions to prevent endless loops (which would result in a crash).")
                .defineInRange("actionJumpLimit", 1000, 10, 10000);
        FUNCTION_NEST_LIMIT = configBuilder
                .comment("Hard limit of nested function calls by spell actions to prevent endless recursion (which would result in a crash).")
                .defineInRange("functionNestLimit", 100, 1, 1000);
        configBuilder.pop();
        
        configBuilder.push("globals");
        GLOBAL_ITEM_COSTS = configBuilder
                .comment("Switch to turn off item costs.")
                .define("itemCosts", true);
        GLOBAL_TERRAIN_DAMAGE = configBuilder
                .comment("Switch to turn off terrain damage. Fire may still be spawned.")
                .define("terrainDamage", true);
        GLOBAL_PVP = configBuilder
                .comment("Switch to turn off PvP for spells. Any negative aspects are not applied to the player anymore if they come from a player source.")
                .define("pvp", true);
        SPELL_TREES = configBuilder
                .comment("Switch to turn off all default spell trees. This is a convenience method so you do not have to manually remove them from the mod file.")
                .define("spellTrees", true);
        configBuilder.pop();
        
        GENERAL_SPEC = configBuilder.build();
    }
}
