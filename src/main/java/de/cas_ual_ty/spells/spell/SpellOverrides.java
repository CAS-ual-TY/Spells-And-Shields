package de.cas_ual_ty.spells.spell;

import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.icon.SpellIcon;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import net.minecraft.network.chat.Component;

import javax.annotation.Nullable;
import java.util.*;

/**
 * Changes a spell tree node makes to the spell it references ({@code n3/overrides}). Uses the same keys as the spell itself:
 * <ul>
 *     <li>{@code s1/title}, {@code s2/icon}, {@code s3/tooltip}, {@code s6/spell_actions}: replace the spell's value</li>
 *     <li>{@code s4/spell_parameters}: merged by name - same name replaces the spell's parameter, new names are added</li>
 *     <li>{@code s5/spell_events}: merged by event - same event replaces the spell's activation, an empty activation removes the hook</li>
 * </ul>
 */
public class SpellOverrides
{
    @Nullable
    private Component title;
    @Nullable
    private SpellIcon icon;
    @Nullable
    private List<Component> tooltip;
    private final List<CtxVar<?>> parameters;
    private final Map<String, String> events;
    @Nullable
    private List<SpellAction> spellActions;

    // same order as the json keys (s1/title ... s6/spell_actions)
    public SpellOverrides(@Nullable Component title, @Nullable SpellIcon icon, @Nullable List<Component> tooltip, List<CtxVar<?>> parameters, Map<String, String> events, @Nullable List<SpellAction> spellActions)
    {
        this.title = title;
        this.icon = icon;
        this.tooltip = tooltip;
        this.parameters = parameters;
        this.events = events;
        this.spellActions = spellActions;
    }

    public SpellOverrides(List<CtxVar<?>> parameters)
    {
        this(null, null, null, parameters, new LinkedHashMap<>(), null);
    }

    public SpellOverrides()
    {
        this(new LinkedList<>());
    }

    public Optional<Component> getTitle()
    {
        return Optional.ofNullable(title);
    }

    public Optional<SpellIcon> getIcon()
    {
        return Optional.ofNullable(icon);
    }

    public Optional<List<Component>> getTooltip()
    {
        return Optional.ofNullable(tooltip);
    }

    public List<CtxVar<?>> getParameters()
    {
        return parameters;
    }

    public Map<String, String> getEvents()
    {
        return events;
    }

    public Optional<List<SpellAction>> getSpellActions()
    {
        return Optional.ofNullable(spellActions);
    }

    public SpellOverrides setTitle(@Nullable Component title)
    {
        this.title = title;
        return this;
    }

    public SpellOverrides setIcon(@Nullable SpellIcon icon)
    {
        this.icon = icon;
        return this;
    }

    /**
     * Replaces the whole tooltip, including any header lines the spell's tooltip starts with.
     */
    public SpellOverrides setTooltip(@Nullable List<Component> tooltip)
    {
        this.tooltip = tooltip;
        return this;
    }

    public SpellOverrides addParameter(CtxVar<?> parameter)
    {
        parameters.add(parameter);
        return this;
    }

    /**
     * @param activation the activation to fire, or "" to remove the spell's hook for this event
     */
    public SpellOverrides putEvent(String event, String activation)
    {
        events.put(event, activation);
        return this;
    }

    public SpellOverrides setSpellActions(@Nullable List<SpellAction> spellActions)
    {
        this.spellActions = spellActions;
        return this;
    }

    public boolean isEmpty()
    {
        return title == null && icon == null && tooltip == null && parameters.isEmpty() && events.isEmpty() && spellActions == null;
    }

    /**
     * @return a new spell with these overrides applied; the base spell is not modified
     */
    public Spell apply(Spell base)
    {
        List<CtxVar<?>> mergedParameters = new ArrayList<>(base.getParameters());
        for(CtxVar<?> parameter : parameters)
        {
            // replaced in place, so the order stays the spell's
            int index = -1;
            for(int i = 0; i < mergedParameters.size() && index < 0; i++)
            {
                if(mergedParameters.get(i).getName().equals(parameter.getName()))
                {
                    index = i;
                }
            }

            if(index >= 0)
            {
                mergedParameters.set(index, parameter);
            }
            else
            {
                mergedParameters.add(parameter);
            }
        }

        Map<String, String> mergedEvents = new LinkedHashMap<>(base.getEvents());
        events.forEach((event, activation) ->
        {
            if(activation.isEmpty())
            {
                mergedEvents.remove(event);
            }
            else
            {
                mergedEvents.put(event, activation);
            }
        });

        return new Spell(
                title != null ? title : base.getTitle(),
                icon != null ? icon : base.getIcon(),
                tooltip != null ? tooltip : base.getTooltip(),
                mergedParameters,
                mergedEvents,
                spellActions != null ? spellActions : base.getSpellActions()
        );
    }

    public SpellOverrides copy()
    {
        return new SpellOverrides(title, icon, tooltip, new LinkedList<>(parameters), new LinkedHashMap<>(events), spellActions);
    }
}
