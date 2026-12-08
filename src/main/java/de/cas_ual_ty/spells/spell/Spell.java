package de.cas_ual_ty.spells.spell;

import de.cas_ual_ty.spells.registers.SpellIconTypes;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.icon.DefaultSpellIcon;
import de.cas_ual_ty.spells.spell.icon.SpellIcon;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.variable.CtxVarType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.*;

public class Spell
{
    protected Component title;
    protected SpellIcon icon;
    protected List<Component> tooltip;
    private List<CtxVar<?>> parameters;
    private Map<String, String> events;
    protected List<SpellAction> spellActions;

    // same order as the json keys (s1/title ... s6/spell_actions)
    public Spell(Component title, SpellIcon icon, List<Component> tooltip, List<CtxVar<?>> parameters, Map<String, String> events, List<SpellAction> spellActions)
    {
        this.title = title;
        this.icon = icon;
        this.tooltip = tooltip;
        this.parameters = parameters;
        this.events = events;
        this.spellActions = spellActions;
    }

    public Spell(SpellIcon icon, Component title, List<Component> tooltip)
    {
        this(title, icon, tooltip, new LinkedList<>(), new LinkedHashMap<>(), new ArrayList<>());
    }
    
    public Spell(SpellIcon icon, Component title)
    {
        this(icon, title, new LinkedList<>());
    }
    
    public Spell(SpellIcon icon, String titleKey)
    {
        this(icon, Component.translatable(titleKey));
    }
    
    public Spell(ResourceLocation icon, Component title)
    {
        this(new DefaultSpellIcon(SpellIconTypes.DEFAULT.get(), icon), title);
    }
    
    public Spell(String modId, String icon, String titleKey)
    {
        this(ResourceLocation.fromNamespaceAndPath(modId, "textures/spell/" + icon + ".png"), Component.translatable(titleKey));
    }
    
    public Spell addTooltip(Component component)
    {
        tooltip.add(component);
        return this;
    }
    
    public Spell addAction(SpellAction action)
    {
        spellActions.add(action);
        return this;
    }
    
    public <T> Spell addParameter(CtxVar<T> ctxVar)
    {
        parameters.add(ctxVar);
        return this;
    }
    
    public <T> Spell addParameter(CtxVarType<T> type, String name, T value)
    {
        return addParameter(new CtxVar<>(type, name, value));
    }
    
    public Spell addEventHook(Object eventId)
    {
        return addEventHook(eventId, eventId);
    }

    public Spell addEventHook(Object eventId, Object activation)
    {
        events.put(eventId.toString(), activation.toString());
        return this;
    }
    
    public List<SpellAction> getSpellActions()
    {
        return spellActions;
    }
    
    public SpellIcon getIcon()
    {
        return icon;
    }
    
    public Component getTitle()
    {
        return title;
    }
    
    public List<Component> getTooltip()
    {
        return tooltip;
    }
    
    public List<CtxVar<?>> getParameters()
    {
        return parameters;
    }
    
    public Map<String, String> getEvents()
    {
        return events;
    }

    @Nullable
    public String getEventActivation(String eventId)
    {
        return events.get(eventId);
    }
    
    public List<Component> makeTooltipList()
    {
        List<Component> tooltip = new LinkedList<>();
        
        tooltip.add(MutableComponent.create(getTitle().getContents()).withStyle(ChatFormatting.YELLOW));
        
        tooltip.addAll(getTooltip());
        
        return tooltip;
    }
}
