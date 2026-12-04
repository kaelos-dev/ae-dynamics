package net.kaelos.aedynamics.client.screen;

import appeng.client.gui.Icon;
import appeng.menu.slot.AppEngSlot;
import com.mojang.blaze3d.systems.RenderSystem;
import net.kaelos.aedynamics.AED;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;

import java.util.List;

final class ModernAe2Ui {
    static final ResourceLocation STATES_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "textures/guis/states.png");
    static final ResourceLocation EXTRA_PANELS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "textures/guis/extra_panels.png");

    static final int STATES_SIZE = 256;
    static final int EXTRA_PANELS_SIZE = 128;

    static final int TOOLBAR_BUTTON_WIDTH = 18;
    static final int TOOLBAR_BUTTON_HEIGHT = 20;
    static final int TAB_BUTTON_SIZE = 20;

    static final int ICON_CLEAR_U = 96;
    static final int ICON_CLEAR_V = 0;
    static final int ICON_ENCODE_U = 128;
    static final int ICON_ENCODE_V = 0;
    static final int ICON_PRIORITY_U = 144;
    static final int ICON_PRIORITY_V = 64;

    static final int SLOT_ICON_U = 240;
    static final int SLOT_ICON_ENCODED_PATTERN_V = 112;
    static final int SLOT_ICON_BLANK_PATTERN_V = 128;
    static final int SLOT_ICON_UPGRADE_V = 208;

    static final int LOCKED_SLOT_OVERLAY_COLOR = 0x99C9CBD5;

    private static final int TOOLBAR_BG_U = 176;
    private static final int TOOLBAR_BG_HOVER_U = 194;
    private static final int TOOLBAR_BG_V = 128;

    private static final int TAB_BG_U = 160;
    private static final int TAB_BG_V = 192;
    private static final int TAB_BG_HOVER_V = 224;

    private static final int PANEL_OUTLINE = 0xFF3D3C4E;
    private static final int PANEL_HIGHLIGHT = 0xFFFFFFFF;
    private static final int PANEL_FILL = 0xFFC9CBD5;
    private static final int PANEL_SHADOW = 0xFF8E93A6;

    private ModernAe2Ui() {}

    static void clearLegacySlotIcons(List<Slot> slots) {
        for (Slot slot : slots) {
            if (slot instanceof AppEngSlot appEngSlot) {
                appEngSlot.setIcon(null);
            }
        }
    }

    static void blitSlotIcon(GuiGraphics guiGraphics, int x, int y, int iconV) {
        guiGraphics.blit(STATES_TEXTURE, x, y, ModernAe2Ui.SLOT_ICON_U, iconV, 16, 16, STATES_SIZE, STATES_SIZE);
    }

    static void renderToolbarButton(GuiGraphics guiGraphics, AbstractWidget widget, Icon icon) {
        if (!widget.visible) {
            return;
        }

        if (icon != null) {
            renderToolbarButton(guiGraphics, widget, icon.x, icon.y);
        } else {
            renderToolbarButtonBackground(guiGraphics, widget);
        }
    }

    static void renderToolbarButton(GuiGraphics guiGraphics, AbstractWidget widget, int iconU, int iconV) {
        if (!widget.visible) {
            return;
        }

        RenderSystem.enableBlend();
        int bgU = widget.isHoveredOrFocused() ? TOOLBAR_BG_HOVER_U : TOOLBAR_BG_U;
        guiGraphics.blit(
                STATES_TEXTURE,
                widget.getX(),
                widget.getY(),
                bgU,
                TOOLBAR_BG_V,
                TOOLBAR_BUTTON_WIDTH,
                TOOLBAR_BUTTON_HEIGHT,
                STATES_SIZE,
                STATES_SIZE
        );

        guiGraphics.blit(STATES_TEXTURE, widget.getX() + 1, widget.getY() + 1, iconU, iconV, 16, 16, STATES_SIZE, STATES_SIZE);
        RenderSystem.disableBlend();
    }

    static void renderTabButton(GuiGraphics guiGraphics, AbstractWidget widget, boolean selected) {
        if (!widget.visible) {
            return;
        }

        RenderSystem.enableBlend();
        int bgV = (widget.isHoveredOrFocused() || selected) ? TAB_BG_HOVER_V : TAB_BG_V;
        guiGraphics.blit(
                STATES_TEXTURE,
                widget.getX(),
                widget.getY(),
                TAB_BG_U,
                bgV,
                TAB_BUTTON_SIZE,
                TAB_BUTTON_SIZE,
                STATES_SIZE,
                STATES_SIZE
        );

        guiGraphics.blit(STATES_TEXTURE, widget.getX() + 2, widget.getY() + 2, ModernAe2Ui.ICON_PRIORITY_U, ModernAe2Ui.ICON_PRIORITY_V, 16, 16, STATES_SIZE, STATES_SIZE);
        RenderSystem.disableBlend();
    }

    static void drawLeftToolbarPanel(GuiGraphics guiGraphics, int offsetX, int offsetY, List<AbstractWidget> buttons) {
        int minX = Integer.MAX_VALUE;
        int maxBottom = Integer.MIN_VALUE;
        for (AbstractWidget btn : buttons) {
            if (btn.visible) {
                minX = Math.min(minX, btn.getX());
                maxBottom = Math.max(maxBottom, btn.getY() + btn.getHeight());
            }
        }

        if (minX == Integer.MAX_VALUE) {
            return;
        }

        int panelLeft = minX - 3;
        int panelRight = offsetX + 2;
        int panelBottom = maxBottom + 5;

        guiGraphics.fill(panelLeft + 1, offsetY + 1, panelRight, panelBottom - 3, PANEL_FILL);
        guiGraphics.fill(panelLeft, offsetY, offsetX + 1, offsetY + 1, PANEL_OUTLINE);
        guiGraphics.fill(panelLeft + 1, offsetY + 1, offsetX + 2, offsetY + 2, PANEL_HIGHLIGHT);
        guiGraphics.fill(panelLeft, offsetY, panelLeft + 1, panelBottom, PANEL_OUTLINE);
        guiGraphics.fill(panelLeft + 1, offsetY + 1, panelLeft + 2, panelBottom - 3, PANEL_HIGHLIGHT);
        guiGraphics.fill(panelLeft + 1, panelBottom - 4, offsetX + 2, panelBottom - 3, PANEL_HIGHLIGHT);
        guiGraphics.fill(panelLeft + 1, panelBottom - 3, offsetX + 1, panelBottom - 1, PANEL_SHADOW);
        guiGraphics.fill(panelLeft, panelBottom - 1, offsetX + 1, panelBottom, PANEL_OUTLINE);
    }

    private static void renderToolbarButtonBackground(GuiGraphics guiGraphics, AbstractWidget widget) {
        RenderSystem.enableBlend();
        int bgU = widget.isHoveredOrFocused() ? TOOLBAR_BG_HOVER_U : TOOLBAR_BG_U;

        guiGraphics.blit(
                STATES_TEXTURE,
                widget.getX(),
                widget.getY(),
                bgU,
                TOOLBAR_BG_V,
                TOOLBAR_BUTTON_WIDTH,
                TOOLBAR_BUTTON_HEIGHT,
                STATES_SIZE,
                STATES_SIZE
        );

        RenderSystem.disableBlend();
    }
}
