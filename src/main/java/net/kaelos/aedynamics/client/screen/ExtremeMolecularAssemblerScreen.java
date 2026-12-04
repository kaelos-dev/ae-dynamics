package net.kaelos.aedynamics.client.screen;

import appeng.api.upgrades.Upgrades;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ProgressBar;
import appeng.core.localization.GuiText;
import appeng.menu.SlotSemantics;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.menu.ExtremeMolecularAssemblerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

public class ExtremeMolecularAssemblerScreen extends AEBaseScreen<ExtremeMolecularAssemblerMenu> {
    public ExtremeMolecularAssemblerScreen(ExtremeMolecularAssemblerMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        this.widgets.add("progressBar", new ProgressBar(menu, style.getImage("progressBar"), ProgressBar.Direction.VERTICAL));
        this.widgets.add("upgrades", new StyledUpgradesPanel(menu.getSlots(SlotSemantics.UPGRADE), this::getCompatibleUpgrades));
    }

    private List<Component> getCompatibleUpgrades() {
        var list = new ArrayList<Component>();
        list.add(GuiText.CompatibleUpgrades.text());
        list.addAll(Upgrades.getTooltipLinesForMachine(ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get().asItem()));
        return list;
    }
}
