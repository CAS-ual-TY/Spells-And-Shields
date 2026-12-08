package de.cas_ual_ty.spells.spell.context;

import de.cas_ual_ty.spells.SpellsConfig;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.spell.compiler.Compiler;
import net.minecraft.world.level.Level;

/**
 * Read-only values usable in formulas by their bare name. They are not context variables: they are computed live from
 * the running context only when a formula uses them, so they cost nothing otherwise and do not show up in debug output.
 * Prefixes: {@code g_} = world/game values, {@code c_} = config values.
 */
public class BuiltinValues
{
    public static final String MIN_BLOCK_HEIGHT = "g_min_block_height";
    public static final String MAX_BLOCK_HEIGHT = "g_max_block_height";
    public static final String GAME_TIME = "g_game_time";
    public static final String DAY_TIME = "g_day_time";
    public static final String DIMENSION = "g_dimension";
    public static final String RAINING = "g_raining";
    public static final String THUNDERING = "g_thundering";
    public static final String IS_DAY = "g_is_day";
    public static final String MOON_PHASE = "g_moon_phase";
    public static final String DIFFICULTY = "g_difficulty";
    public static final String DIFFICULTY_LEVEL = "g_difficulty_level";
    public static final String HARDCORE = "g_hardcore";
    public static final String SEA_LEVEL = "g_sea_level";
    public static final String PLAYER_COUNT = "g_player_count";
    
    public static final String PVP = "c_pvp";
    public static final String ITEM_COSTS = "c_item_costs";
    public static final String TERRAIN_DAMAGE = "c_terrain_damage";
    
    public static void register()
    {
        Compiler.registerContextValue(MIN_BLOCK_HEIGHT, CtxVarTypes.INT, ctx -> ctx.getLevel().getMinBuildHeight());
        Compiler.registerContextValue(MAX_BLOCK_HEIGHT, CtxVarTypes.INT, ctx -> ctx.getLevel().getMaxBuildHeight() - 1);
        // int: overflows only after ~3.4 years of world time
        Compiler.registerContextValue(GAME_TIME, CtxVarTypes.INT, ctx -> (int) ctx.getLevel().getGameTime());
        Compiler.registerContextValue(DAY_TIME, CtxVarTypes.INT, ctx -> (int) (ctx.getLevel().getDayTime() % 24000L));
        Compiler.registerContextValue(DIMENSION, CtxVarTypes.STRING, ctx -> ctx.getLevel().dimension().location().toString());
        Compiler.registerContextValue(RAINING, CtxVarTypes.BOOLEAN, ctx -> ctx.getLevel().isRaining());
        Compiler.registerContextValue(THUNDERING, CtxVarTypes.BOOLEAN, ctx -> ctx.getLevel().isThundering());
        Compiler.registerContextValue(IS_DAY, CtxVarTypes.BOOLEAN, ctx -> ctx.getLevel().isDay());
        Compiler.registerContextValue(MOON_PHASE, CtxVarTypes.INT, ctx -> ctx.getLevel().getMoonPhase());
        Compiler.registerContextValue(DIFFICULTY, CtxVarTypes.STRING, ctx -> ctx.getLevel().getDifficulty().getKey());
        Compiler.registerContextValue(DIFFICULTY_LEVEL, CtxVarTypes.INT, ctx -> ctx.getLevel().getDifficulty().getId());
        Compiler.registerContextValue(HARDCORE, CtxVarTypes.BOOLEAN, ctx -> ctx.getLevel().getLevelData().isHardcore());
        Compiler.registerContextValue(SEA_LEVEL, CtxVarTypes.INT, ctx -> ctx.getLevel().getSeaLevel());
        Compiler.registerContextValue(PLAYER_COUNT, CtxVarTypes.INT, ctx -> playerCount(ctx.getLevel()));
        
        Compiler.registerContextValue(PVP, CtxVarTypes.BOOLEAN, ctx -> SpellsConfig.GLOBAL_PVP.get());
        Compiler.registerContextValue(ITEM_COSTS, CtxVarTypes.BOOLEAN, ctx -> SpellsConfig.GLOBAL_ITEM_COSTS.get());
        Compiler.registerContextValue(TERRAIN_DAMAGE, CtxVarTypes.BOOLEAN, ctx -> SpellsConfig.GLOBAL_TERRAIN_DAMAGE.get());
    }
    
    private static int playerCount(Level level)
    {
        // client side (particle formulas) has no server: fall back to the players in the client's level
        return level.getServer() != null ? level.getServer().getPlayerCount() : level.players().size();
    }
}
