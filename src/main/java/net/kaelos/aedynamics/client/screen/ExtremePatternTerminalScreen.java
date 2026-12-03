package net.kaelos.aedynamics.client.screen;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.Icon;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.IconButton;
import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;
import net.kaelos.aedynamics.menu.ExtremePatternTerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class ExtremePatternTerminalScreen extends AEBaseScreen<ExtremePatternTerminalMenu> {
    private static final SlotSemantic[] DRAWN_SLOT_SEMANTICS = {
            SlotSemantics.CRAFTING_GRID,
            SlotSemantics.CRAFTING_RESULT,
            SlotSemantics.BLANK_PATTERN,
            SlotSemantics.ENCODED_PATTERN,
            SlotSemantics.PLAYER_INVENTORY,
            SlotSemantics.PLAYER_HOTBAR
    };

    public ExtremePatternTerminalScreen(ExtremePatternTerminalMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        var encodeBtn = new IconButton(btn -> menu.encode()) {
            @Override
            protected Icon getIcon() {
                return Icon.ENTER;
            }
        };
        encodeBtn.setMessage(Component.translatable("gui.aedynamics.encode_pattern"));
        widgets.add("encodePattern", encodeBtn);

        var clearBtn = new IconButton(btn -> menu.clear()) {
            @Override
            protected Icon getIcon() {
                return Icon.CLEAR;
            }
        };
        clearBtn.setMessage(Component.translatable("gui.aedynamics.clear_grid"));
        widgets.add("clearPattern", clearBtn);
    }

    @Override
    public void drawBG(GuiGraphics guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY, float partialTicks) {
        super.drawBG(guiGraphics, offsetX, offsetY, mouseX, mouseY, partialTicks);
        var slotBlitter = Icon.SLOT_BACKGROUND.getBlitter();
        for (SlotSemantic semantic : DRAWN_SLOT_SEMANTICS) {
            for (Slot slot : this.menu.getSlots(semantic)) {
                slotBlitter
                        .dest(offsetX + slot.x - 1, offsetY + slot.y - 1)
                        .blit(guiGraphics);
            }
        }
    }
}
