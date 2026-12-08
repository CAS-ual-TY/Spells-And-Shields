package de.cas_ual_ty.spells.spell.context;

public enum BuiltinVariables
{
    MANA_COST("mana_cost"),
    DELAY_TIME("delay_time"),
    DELAY_UUID("delay_uuid"),
    SPELL_SLOT("spell_slot"),
    SPELL_ID("spell_id"),
    TREE_ID("tree_id"),
    NODE_ID("node_id"),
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
