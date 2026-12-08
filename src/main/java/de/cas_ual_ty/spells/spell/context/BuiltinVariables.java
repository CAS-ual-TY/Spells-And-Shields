package de.cas_ual_ty.spells.spell.context;

public enum BuiltinVariables
{
    MANA_COST("mana_cost"),
    DELAY_TIME("delay_time"),
    DELAY_UUID("delay_uuid"),
    SPELL_SLOT("spell_slot"),
    MIN_BLOCK_HEIGHT("g_min_block_height"),
    MAX_BLOCK_HEIGHT("g_max_block_height"),
    GAME_TIME("g_game_time"),
    DAY_TIME("g_day_time"),
    DIMENSION("g_dimension"),
    PVP("c_pvp"),
    ITEM_COSTS("c_item_costs"),
    TERRAIN_DAMAGE("c_terrain_damage"),
    EVENT_IS_CANCELED("event_is_canceled");
    
    public final String name;
    
    BuiltinVariables(String name)
    {
        this.name = name;
    }
    
    @Override
    public String toString()
    {
        return name;
    }
}
