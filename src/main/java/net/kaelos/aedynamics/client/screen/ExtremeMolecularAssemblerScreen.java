package net.kaelos.aedynamics.client.screen;

import appeng.api.upgrades.Upgrades;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.Icon;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ProgressBar;
import appeng.client.gui.widgets.UpgradesPanel;
import appeng.core.localization.GuiText;
import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.menu.ExtremeMolecularAssemblerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;

public class ExtremeMolecularAssemblerScreen extends AEBaseScreen<ExtremeMolecularAssemblerMenu> {
    private static final SlotSemantic[] DRAWN_SLOT_SEMANTICS = {
            SlotSemantics.MACHINE_OUTPUT,
            SlotSemantics.PLAYER_INVENTORY,
            SlotSemantics.PLAYER_HOTBAR
    };

    public ExtremeMolecularAssemblerScreen(ExtremeMolecularAssemblerMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        this.widgets.add("progressBar", new ProgressBar(menu, style.getImage("progressBar"), ProgressBar.Direction.VERTICAL));
        this.widgets.add("upgrades", new UpgradesPanel(menu.getSlots(SlotSemantics.UPGRADE), this::getCompatibleUpgrades));
    }

    @Override
    public void drawBG(GuiGraphics guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY, float partialTicks) {
        super.drawBG(guiGraphics, offsetX, offsetY, mouseX, mouseY, partialTicks);
        var slotBlitter = Icon.SLOT_BACKGROUND.getBlitter();
        for (var semantic : DRAWN_SLOT_SEMANTICS) {
            for (Slot slot : this.menu.getSlots(semantic)) {
                slotBlitter.dest(offsetX + slot.x - 1, offsetY + slot.y - 1).blit(guiGraphics);
            }
        }
    }

    private List<Component> getCompatibleUpgrades() {
        var list = new ArrayList<Component>();
        list.add(GuiText.CompatibleUpgrades.text());
        list.addAll(Upgrades.getTooltipLinesForMachine(ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get().asItem()));
        return list;
    }
}
