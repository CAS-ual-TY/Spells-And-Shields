package de.cas_ual_ty.spells.client;

import net.minecraft.resources.ResourceLocation;
import de.cas_ual_ty.spells.capability.ProgressHolder;
import de.cas_ual_ty.spells.capability.ManaHolder;
import de.cas_ual_ty.spells.progression.FullSpellNodeId;
import de.cas_ual_ty.spells.registers.Spells;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

public class SpellsClientUtil
{
    public static java.util.Optional<ManaHolder> getClientManaHolder()
    {
        if(Minecraft.getInstance().player != null)
        {
            return ManaHolder.getManaHolder(Minecraft.getInstance().player);
        }
        else
        {
            return java.util.Optional.empty();
        }
    }
    
    public static Level getClientLevel()
    {
        return Minecraft.getInstance().level;
    }
    
    public static Player getClientPlayer()
    {
        return Minecraft.getInstance().player;
    }
    
    /**
     * @param slot the spell slot the spell is in, or -1 (then lines containing {@code {keybind}} are hidden)
     */
    public static void renderSpellTooltip(GuiGraphics guiGraphics, Font font, SpellInstance spellInstance, int slot, @Nullable FullSpellNodeId nodeId, int mouseX, int mouseY)
    {
        List<Component> tooltip = SpellTooltipFormatter.format(spellInstance.getResolvedSpell().makeTooltipList(), name ->
        {
            if(name.equals(KEYBIND_PLACEHOLDER))
            {
                // outside of a slot (eg. spell tree) there is no key: the whole line is hidden
                return slot >= 0 ? SpellsKeyBindings.getTooltip(slot) : SpellTooltipFormatter.HIDE_LINE;
            }
            if(name.startsWith(PROGRESS_PLACEHOLDER))
            {
                ResourceLocation id = ResourceLocation.tryParse(name.substring(PROGRESS_PLACEHOLDER.length()));
                Player player = getClientPlayer();
                return id == null || player == null ? null : ProgressHolder.getHolder(player).map(holder -> holder.get(id)).orElse(0);
            }
            return getTooltipValue(spellInstance, name);
        });
        
        if(SpellsClientConfig.SHOW_IDS.get())
        {
            Registry<Spell> spellRegistry = Spells.getRegistry(getClientLevel());
            tooltip.add(Component.literal(spellInstance.getSpell().unwrap().map(ResourceKey::location, spellRegistry::getKey).toString()).withStyle(ChatFormatting.DARK_GRAY));
            
            if(nodeId != null)
            {
                tooltip.add(Component.literal(nodeId.getIDText()).withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        
        guiGraphics.renderTooltip(font, tooltip, Optional.empty(), mouseX, mouseY);
    }
    
    public static final String KEYBIND_PLACEHOLDER = "keybind";
    public static final String PROGRESS_PLACEHOLDER = "progress:";

    /**
     * Value for a tooltip placeholder: a parameter of the resolved spell (spell tree node overrides included).
     */
    @Nullable
    public static Object getTooltipValue(SpellInstance spellInstance, String name)
    {
        for(CtxVar<?> var : spellInstance.getResolvedSpell().getParameters())
        {
            if(var.getName().equals(name))
            {
                return var.getValue();
            }
        }
        
        return null;
    }
}
