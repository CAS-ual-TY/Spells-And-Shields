package de.cas_ual_ty.spells.client.progression;

import com.mojang.blaze3d.systems.RenderSystem;
import de.cas_ual_ty.spells.capability.SpellHolder;
import de.cas_ual_ty.spells.client.SpellsClientUtil;
import de.cas_ual_ty.spells.client.hud.SpellIconRegistry;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.icon.SpellIcon;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementWidgetType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import javax.annotation.Nullable;

import java.util.function.IntConsumer;

public class SpellSlotWidget extends Button
{
    public final int slot;
    public final Font font;
    
    public SpellSlotWidget(int x, int y, int slot, Font font, IntConsumer onPress)
    {
        super(x, y, SpellNodeWidget.FRAME_WIDTH, SpellNodeWidget.FRAME_HEIGHT, Component.empty(), (b) -> onPress.accept(slot), DEFAULT_NARRATION);
        this.slot = slot;
        this.font = font;
    }
    
    protected void renderFrame(GuiGraphics guiGraphics, int mouseX, int mouseY, SpellHolder spellHolder, SpellInstance spell, @Nullable String overlay)
    {
        if(!active || isMouseOver(mouseX, mouseY) || overlay != null)
        {
            // white frame
            guiGraphics.blitSprite(AdvancementWidgetType.UNOBTAINED.frameSprite(AdvancementType.GOAL), getX(), getY(), SpellNodeWidget.FRAME_WIDTH, SpellNodeWidget.FRAME_HEIGHT);
        }
        else
        {
            // gold frame
            guiGraphics.blitSprite(AdvancementWidgetType.OBTAINED.frameSprite(AdvancementType.GOAL), getX(), getY(), SpellNodeWidget.FRAME_WIDTH, SpellNodeWidget.FRAME_HEIGHT);
        }
    }

    protected void renderCooldownOverlay(GuiGraphics guiGraphics, SpellHolder spellHolder, SpellInstance spell, String overlay)
    {
        guiGraphics.drawCenteredString(font, overlay, getX() + SpellNodeWidget.FRAME_WIDTH/2, getY() + (SpellNodeWidget.FRAME_HEIGHT - font.lineHeight) / 2, -1);
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float deltaTick)
    {
        Player player = Minecraft.getInstance().player;

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.enableDepthTest();

        if(player != null)
        {
            SpellHolder.getSpellHolder(player).ifPresent(spellHolder ->
            {
                String overlay = spellHolder.getSlotOverlay(slot);
                SpellInstance spell = spellHolder.getSpell(slot);

                if(spell == null || spell.getSpell() == null)
                {
                    RenderSystem.enableBlend();
                    renderFrame(guiGraphics, mouseX, mouseY, spellHolder, spell, overlay);
                    RenderSystem.disableBlend();
                    return;
                }

                if(overlay != null)
                {
                    RenderSystem.setShaderColor(0.5F, 0.5F, 0.5F, 1F);
                }

                RenderSystem.enableBlend();
                renderFrame(guiGraphics, mouseX, mouseY, spellHolder, spell, overlay);
                RenderSystem.disableBlend();
                SpellIcon icon = spell.getResolvedSpell().getIcon();
                SpellIconRegistry.render(icon, guiGraphics, SpellNodeWidget.FRAME_WIDTH, SpellNodeWidget.FRAME_HEIGHT, getX(), getY(), deltaTick);

                if(overlay != null)
                {
                    RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
                    RenderSystem.enableBlend();
                    renderCooldownOverlay(guiGraphics, spellHolder, spell, overlay);
                    RenderSystem.disableBlend();
                }
            });
        }
    }
    
    @Override
    public boolean isMouseOver(double mouseX, double mouseY)
    {
        return visible && mouseX >= (double) getX() && mouseY >= (double) getY() && mouseX < (double) (getX() + width) && mouseY < (double) (getY() + height);
    }
    
    public static void spellSlotToolTip(Screen screen, GuiGraphics guiGraphics, int mouseX, int mouseY, int slot)
    {
        Player player = Minecraft.getInstance().player;
        
        if(player != null)
        {
            SpellHolder.getSpellHolder(player).ifPresent(spellHolder ->
            {
                SpellInstance spell = spellHolder.getSpell(slot);
                
                if(spell != null && spell.getSpell() != null)
                {
                    RenderSystem.enableDepthTest();
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate(0, 0, 10D);
                    
                    SpellsClientUtil.renderSpellTooltip(guiGraphics, Minecraft.getInstance().font, spell, slot, spell.getNodeId(), mouseX, mouseY);
                    
                    guiGraphics.pose().popPose();
                }
            });
        }
    }
}
