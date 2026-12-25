package de.cas_ual_ty.spells.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.capability.ManaHolder;
import de.cas_ual_ty.spells.client.SpellsClientConfig;
import de.cas_ual_ty.spells.registers.BuiltInRegisters;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Random;

public class ManaRenderer implements LayeredDraw.Layer
{

    protected Minecraft minecraft;

    protected final Random random = new Random();

    protected int lastMana;
    protected int displayMana;
    protected long lastManaTime;
    protected long manaBlinkTime;

    protected long lastManaChangeTime;

    protected final boolean above;
    protected final boolean right;

    public ManaRenderer(boolean above, boolean right)
    {
        minecraft = Minecraft.getInstance();
        this.above = above;
        this.right = right;
    }

    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker)
    {
        int width = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int height = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        Player player = Minecraft.getInstance().player;
        if(above == SpellsClientConfig.MANA_ABOVE_FOOD.get() && right == !SpellsClientConfig.MANA_BY_HEALTH.get() && !Minecraft.getInstance().options.hideGui && player != null && !player.isSpectator() && !player.isCreative())
        {
            renderMana(width, height, guiGraphics);
        }
    }

    public void renderMana(int width, int height, GuiGraphics guiGraphics)
    {
        if(minecraft.getCameraEntity() instanceof Player player)
        {
            RenderSystem.enableBlend();

            Gui gui = Minecraft.getInstance().gui;

            ManaHolder.getManaHolder(player).ifPresent(manaHolder ->
            {
                float maxMana = manaHolder.getMaxMana();

                if(maxMana <= 0)
                {
                    return;
                }

                int mana = Mth.ceil(manaHolder.getMana());

                if(manaHolder.getMana() >= maxMana)
                {
                    if(mana != lastMana)
                    {
                        lastManaChangeTime = Util.getMillis();
                    }

                    int hideManaTime = SpellsClientConfig.MANA_HIDE_DELAY.get();
                    if(hideManaTime != 0 && UnitType.forPlayer(player) == UnitType.NORMAL && (Util.getMillis() - lastManaChangeTime) >= hideManaTime * 50L)
                    {
                        return;
                    }
                }

                boolean highlight = manaBlinkTime > (long) gui.getGuiTicks() && (manaBlinkTime - (long) gui.getGuiTicks()) / 3L % 2L == 1L;

                if(mana < lastMana && manaHolder.changeTime > 0)
                {
                    lastManaTime = Util.getMillis();
                    manaBlinkTime = gui.getGuiTicks() + 20;
                }
                else if(mana > lastMana && manaHolder.changeTime > 0)
                {
                    lastManaTime = Util.getMillis();
                    manaBlinkTime = gui.getGuiTicks() + 10;
                }

                if(Util.getMillis() - lastManaTime > 1000L)
                {
                    lastMana = mana;
                    displayMana = mana;
                    lastManaTime = Util.getMillis();
                }

                lastMana = mana;
                int manaLast = displayMana;

                float manaMax = Math.max(maxMana, Math.max(manaLast, mana));
                int extra = Mth.ceil(manaHolder.getExtraMana());

                int rows = Mth.ceil((manaMax + extra) / 2F / 10F);
                int rowHeight = Math.max(10 - (rows - 2), 3);

                random.setSeed(gui.getGuiTicks() * 27L);

                int left = right ? width / 2 + 10 : width / 2 - 91;

                int top = height - (right ? gui.rightHeight : gui.leftHeight);

                int regen = -1;

                if(player.hasEffect(BuiltInRegisters.REPLENISHMENT_EFFECT))
                {
                    regen = gui.getGuiTicks() % Mth.ceil(manaMax + 5F);
                }

                renderUnit(guiGraphics, player, left, top, rowHeight, regen, manaMax, mana, manaLast, extra, highlight);

                int change = (rows * rowHeight) + (rowHeight != 10 ? 10 - rowHeight : 0);

                if(right)
                {
                    gui.rightHeight += change;
                }
                else
                {
                    gui.leftHeight += change;
                }
            });

            RenderSystem.disableBlend();
        }
    }

    protected void renderUnit(GuiGraphics guiGraphics, Player player, int left, int top, int rowHeight, int regen, float manaMax, int mana, int manaLast, int extra, boolean highlight)
    {
        UnitType unitType = UnitType.forPlayer(player);

        int v = 0;
        int totalUnits = Mth.ceil((double) manaMax / 2D);
        int totalExtraUnits = Mth.ceil((double) extra / 2D);
        int manaCeil = totalUnits * 2;
        boolean fillFromRight = SpellsClientConfig.MANA_FILL_FROM_RIGHT.get();

        for(int idx = totalUnits + totalExtraUnits - 1; idx >= 0; --idx)
        {
            int row = idx / 10;
            int column = idx % 10;
            int x = left + (fillFromRight ? 9 - column : column) * 8;
            int y = top - row * rowHeight;

            if(SpellsClientConfig.MANA_JITTER.get() && mana + extra <= 4)
            {
                y += random.nextInt(2);
            }

            if(idx < totalUnits && idx == regen)
            {
                y -= 2;
            }

            renderUnit(guiGraphics, UnitType.CONTAINER, x, y, v, highlight, false);

            int idx2 = idx * 2;
            boolean renderExtra = idx >= totalUnits;

            if(renderExtra)
            {
                int i = idx2 - manaCeil;
                if(i < extra)
                {
                    boolean half = i + 1 == extra;
                    renderUnit(guiGraphics, UnitType.EXTRA, x, y, v, false, half);
                }
            }

            if(highlight && idx2 < manaLast)
            {
                boolean half = idx2 + 1 == manaLast;
                renderUnit(guiGraphics, unitType, x, y, v, true, half);
            }

            if(idx2 < mana)
            {
                boolean half = idx2 + 1 == mana;
                renderUnit(guiGraphics, unitType, x, y, v, false, half);
            }
        }
    }

    private void renderUnit(GuiGraphics guiGraphics, UnitType unitType, int x, int y, int v, boolean highlight, boolean half)
    {
        guiGraphics.blitSprite(unitType.getSprite(half, highlight), x, y, 9, 9);
    }

    public enum UnitType
    {
        CONTAINER("container", false),
        NORMAL("", true),
        DRAINED("drained_", true),
        EXTRA("extra_", false);

        private final ResourceLocation full;
        private final ResourceLocation half;
        private final ResourceLocation fullBlinking;
        private final ResourceLocation halfBlinking;

        UnitType(String prefix, boolean canBlink)
        {
            if(prefix.equals("container"))
            {
                // container has no half variant, only a blinking one
                full = sprite("container");
                half = full;
                fullBlinking = sprite("container_blinking");
                halfBlinking = fullBlinking;
            }
            else
            {
                full = sprite(prefix + "full");
                half = sprite(prefix + "half");
                fullBlinking = canBlink ? sprite(prefix + "full_blinking") : full;
                halfBlinking = canBlink ? sprite(prefix + "half_blinking") : half;
            }
        }

        public ResourceLocation getSprite(boolean half, boolean highlight)
        {
            if(highlight)
            {
                return half ? halfBlinking : fullBlinking;
            }
            return half ? this.half : full;
        }

        private static ResourceLocation sprite(String name)
        {
            return ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "hud/mana/" + name);
        }

        static UnitType forPlayer(Player player)
        {
            if(player.hasEffect(BuiltInRegisters.LEAKING_MOB_EFFECT))
            {
                return DRAINED;
            }
            else
            {
                return NORMAL;
            }
        }
    }

    private static void registerGuiLayers(RegisterGuiLayersEvent event)
    {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "player_mana_above_hunger"), new ManaRenderer(true, true));
        event.registerAbove(VanillaGuiLayers.PLAYER_HEALTH, ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "player_mana_below_hunger"), new ManaRenderer(true, false));
        event.registerBelow(VanillaGuiLayers.FOOD_LEVEL, ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "player_mana_above_health"), new ManaRenderer(false, true));
        event.registerBelow(VanillaGuiLayers.PLAYER_HEALTH, ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "player_mana_below_health"), new ManaRenderer(false, false));
    }

    public static void register(IEventBus modEventBus)
    {
        modEventBus.addListener(ManaRenderer::registerGuiLayers);
    }
}
