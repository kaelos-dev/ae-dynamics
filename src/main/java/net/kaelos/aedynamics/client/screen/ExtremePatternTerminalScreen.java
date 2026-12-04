package net.kaelos.aedynamics.client.screen;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ITooltip;
import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;
import com.mojang.blaze3d.systems.RenderSystem;
import net.kaelos.aedynamics.menu.ExtremePatternTerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ExtremePatternTerminalScreen extends AEBaseScreen<ExtremePatternTerminalMenu> {
    public ExtremePatternTerminalScreen(ExtremePatternTerminalMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);

        this.widgets.add("clearPattern", new TerminalSpriteButton(
                Component.translatable("gui.aedynamics.clear_grid"),
                ModernAe2Ui.ICON_CLEAR_U,
                ModernAe2Ui.ICON_CLEAR_V,
                btn -> menu.clear()
        ));

        this.widgets.add("encodePattern", new TerminalSpriteButton(
                Component.translatable("gui.aedynamics.encode_pattern"),
                ModernAe2Ui.ICON_ENCODE_U,
                ModernAe2Ui.ICON_ENCODE_V,
                btn -> menu.encode()
        ));
    }

    @Override
    public void drawBG(GuiGraphics guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY, float partialTicks) {
        super.drawBG(guiGraphics, offsetX, offsetY, mouseX, mouseY, partialTicks);
        RenderSystem.enableBlend();
        drawEmptySlotIcon(guiGraphics, offsetX, offsetY, SlotSemantics.BLANK_PATTERN, ModernAe2Ui.SLOT_ICON_BLANK_PATTERN_V);
        drawEmptySlotIcon(guiGraphics, offsetX, offsetY, SlotSemantics.ENCODED_PATTERN, ModernAe2Ui.SLOT_ICON_ENCODED_PATTERN_V);
        RenderSystem.disableBlend();
    }

    private void drawEmptySlotIcon(GuiGraphics guiGraphics, int offsetX, int offsetY, SlotSemantic semantic, int iconV) {
        for (Slot slot : this.menu.getSlots(semantic)) {
            if (slot.isActive() && !slot.hasItem()) {
                ModernAe2Ui.blitSlotIcon(guiGraphics, offsetX + slot.x, offsetY + slot.y, iconV);
            }
        }
    }

    private static class TerminalSpriteButton extends Button implements ITooltip {
        private final int iconU;
        private final int iconV;

        public TerminalSpriteButton(Component tooltip, int iconU, int iconV, OnPress onPress) {
            super(0, 0, ModernAe2Ui.TOOLBAR_BUTTON_WIDTH, ModernAe2Ui.TOOLBAR_BUTTON_HEIGHT, tooltip, onPress, DEFAULT_NARRATION);
            this.iconU = iconU;
            this.iconV = iconV;
        }

        @Override
        public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            ModernAe2Ui.renderToolbarButton(guiGraphics, this, this.iconU, this.iconV);
        }

        @Override
        public List<Component> getTooltipMessage() {
            return List.of(getMessage());
        }

        @Override
        public Rect2i getTooltipArea() {
            return new Rect2i(getX(), getY(), this.width, this.height);
        }

        @Override
        public boolean isTooltipAreaVisible() {
            return this.visible;
        }
    }
}
