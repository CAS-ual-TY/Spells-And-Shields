package de.cas_ual_ty.spells.spell;

import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.variable.CtxVar;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * A reusable, named sequence of {@link SpellAction}s, callable from a spell (or another function) via
 * {@code call_function}. Unlike {@link Spell}, a function has no icon/title/mana cost/tooltip/events of its own -
 * it is purely a body of actions, entered directly at whatever activation the caller was on when it called in.
 * <p>
 * A call runs in its own, isolated scope (see {@link de.cas_ual_ty.spells.spell.context.SpellContext#runFunction}):
 * the function only sees what the caller maps in, the builtin variables, and its {@link #parameters}; only the
 * mapped names come back out, everything else it creates is discarded after the call.
 * <p>
 * {@link #parameters} are default variable values, applied as the function starts wherever nothing was mapped in
 * under that name. A caller's explicit {@code call_function} {@code parameters} always win, they are applied
 * afterward.
 * <p>
 * {@link #defaultActivations}/{@link #defaultVariables}/{@link #defaultTargets} are the function's default
 * {@code host -> internal} translation maps - its conventional interface (eg. {@code owner -> _owner}).
 * {@code call_function} merges the caller's own maps on top of them (a caller entry replaces the default entries
 * with the same host or internal name), so a caller only lists what differs.
 */
public class SpellFunction
{
    protected List<CtxVar<?>> parameters;
    protected List<SpellAction> actions;
    protected Map<String, String> defaultActivations;
    protected Map<String, String> defaultVariables;
    protected Map<String, String> defaultTargets;

    public SpellFunction(List<CtxVar<?>> parameters, List<SpellAction> actions, Map<String, String> defaultActivations, Map<String, String> defaultVariables, Map<String, String> defaultTargets)
    {
        this.parameters = parameters;
        this.actions = actions;
        this.defaultActivations = defaultActivations;
        this.defaultVariables = defaultVariables;
        this.defaultTargets = defaultTargets;
    }

    public SpellFunction(List<CtxVar<?>> parameters, List<SpellAction> actions)
    {
        this(parameters, actions, Map.of(), Map.of(), Map.of());
    }

    public SpellFunction(List<SpellAction> actions)
    {
        this(new LinkedList<>(), actions);
    }

    public List<CtxVar<?>> getParameters()
    {
        return parameters;
    }

    public List<SpellAction> getActions()
    {
        return actions;
    }

    public Map<String, String> getDefaultActivations()
    {
        return defaultActivations;
    }

    public Map<String, String> getDefaultVariables()
    {
        return defaultVariables;
    }

    public Map<String, String> getDefaultTargets()
    {
        return defaultTargets;
    }
}
