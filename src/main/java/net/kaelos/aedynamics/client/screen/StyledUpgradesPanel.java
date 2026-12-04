package net.kaelos.aedynamics.client.screen;

import appeng.client.Point;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.ICompositeWidget;
import appeng.client.gui.Tooltip;
import appeng.client.gui.widgets.UpgradesPanel;
import appeng.menu.slot.AppEngSlot;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class StyledUpgradesPanel implements ICompositeWidget {
    private static final int MAX_ROWS = 8;
    private static final int SLOT_SIZE = 18;
    private static final int BORDER_TOP = 5;
    private static final int BORDER_RIGHT = 5;
    private static final int BORDER_BOTTOM = 7;
    private static final int SLOT_FRAME_COLOR = 0xFFFFFFFF;

    private final UpgradesPanel delegate;
    private final List<Slot> upgradeSlots;
    private final List<AppEngSlot> enabledSlots = new ArrayList<>();
    private Point panelPosition = Point.ZERO;

    public StyledUpgradesPanel(List<Slot> slots, Supplier<List<Component>> tooltipSupplier) {
        ModernAe2Ui.clearLegacySlotIcons(slots);
        this.delegate = new UpgradesPanel(slots, tooltipSupplier);
        this.upgradeSlots = slots;
    }

    @Override
    public void setPosition(Point position) {
        this.delegate.setPosition(position);
        this.panelPosition = position;
    }

    @Override
    public void setSize(int width, int height) {
        this.delegate.setSize(width, height);
    }

    @Override
    public Rect2i getBounds() {
        return this.delegate.getBounds();
    }

    @Override
    public void populateScreen(Consumer<AbstractWidget> addWidget, Rect2i bounds, AEBaseScreen<?> screen) {
        this.delegate.populateScreen(addWidget, bounds, screen);
    }

    @Override
    public void updateBeforeRender() {
        this.delegate.updateBeforeRender();
    }

    @Override
    public boolean isVisible() {
        return this.delegate.isVisible();
    }

    @Override
    public void addExclusionZones(List<Rect2i> exclusionZones, Rect2i screenBounds) {
        this.delegate.addExclusionZones(exclusionZones, screenBounds);
    }

    @Nullable
    @Override
    public Tooltip getTooltip(int mouseX, int mouseY) {
        return this.delegate.getTooltip(mouseX, mouseY);
    }

    @Override
    public void drawBackgroundLayer(GuiGraphics guiGraphics, Rect2i bounds, Point mouse) {
        this.enabledSlots.clear();
        for (Slot slot : this.upgradeSlots) {
            if (slot instanceof AppEngSlot appEngSlot && appEngSlot.isSlotEnabled()) {
                this.enabledSlots.add(appEngSlot);
            }
        }

        int slotCount = this.enabledSlots.size();
        if (slotCount == 0) {
            return;
        }

        int originX = bounds.getX() + this.panelPosition.getX() + 7;
        int originY = bounds.getY() + this.panelPosition.getY() + 7;

        RenderSystem.enableBlend();
        for (int i = 0; i < slotCount; i++) {
            int row = i % MAX_ROWS;
            int col = i / MAX_ROWS;
            int slotX = originX + col * SLOT_SIZE;
            int slotY = originY + row * SLOT_SIZE;

            boolean topBorder = row == 0;
            boolean rightBorder = i + MAX_ROWS >= slotCount;
            boolean bottomBorder = row == MAX_ROWS - 1 || i == slotCount - 1;

            drawStyledSlot(guiGraphics, slotX, slotY, topBorder, rightBorder, bottomBorder);

            if (!this.enabledSlots.get(i).hasItem()) {
                ModernAe2Ui.blitSlotIcon(
                        guiGraphics,
                        slotX + 1,
                        slotY + 1,
                        ModernAe2Ui.SLOT_ICON_UPGRADE_V
                );
            }
        }

        int columns = (slotCount + MAX_ROWS - 1) / MAX_ROWS;
        for (int col = 0; col < columns; col++) {
            int rowsInCol = Math.min(MAX_ROWS, slotCount - col * MAX_ROWS);
            int colX = originX + col * SLOT_SIZE;
            int colHeight = rowsInCol * SLOT_SIZE;
            guiGraphics.fill(colX, originY, colX + SLOT_SIZE, originY + 1, SLOT_FRAME_COLOR);
            guiGraphics.fill(colX, originY + colHeight - 1, colX + SLOT_SIZE, originY + colHeight, SLOT_FRAME_COLOR);
            guiGraphics.fill(colX, originY, colX + 1, originY + colHeight, SLOT_FRAME_COLOR);
            guiGraphics.fill(colX + SLOT_SIZE - 1, originY, colX + SLOT_SIZE, originY + colHeight, SLOT_FRAME_COLOR);
        }

        RenderSystem.disableBlend();
    }

    private static void drawStyledSlot(
            GuiGraphics guiGraphics,
            int x,
            int y,
            boolean topBorder,
            boolean rightBorder,
            boolean bottomBorder
    ) {
        int srcY = BORDER_TOP;
        int width = SLOT_SIZE;
        int height = SLOT_SIZE;

        if (rightBorder) {
            width += BORDER_RIGHT;
        }

        if (topBorder) {
            y -= BORDER_TOP;
            srcY = 0;
            height += BORDER_TOP;
        }

        if (bottomBorder) {
            height += BORDER_BOTTOM;
        }

        guiGraphics.blit(
                ModernAe2Ui.EXTRA_PANELS_TEXTURE,
                x,
                y,
                0,
                srcY,
                width,
                height,
                ModernAe2Ui.EXTRA_PANELS_SIZE,
                ModernAe2Ui.EXTRA_PANELS_SIZE
        );
    }
}
