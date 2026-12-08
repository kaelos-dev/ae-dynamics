package net.kaelos.aedynamics.client.screen.molecularassembler;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ProgressBar;
import appeng.client.gui.widgets.UpgradesPanel;
import appeng.menu.SlotSemantics;
import net.kaelos.aedynamics.menu.molecularassembler.ExtremeMolecularAssemblerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ExtremeMolecularAssemblerScreen extends AEBaseScreen<ExtremeMolecularAssemblerMenu> {
    public ExtremeMolecularAssemblerScreen(ExtremeMolecularAssemblerMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        this.widgets.add("progressBar", new ProgressBar(menu, style.getImage("progressBar"), ProgressBar.Direction.VERTICAL));
        this.widgets.add("upgrades", new UpgradesPanel(menu.getSlots(SlotSemantics.UPGRADE), menu.getAssembler()));
    }
}
