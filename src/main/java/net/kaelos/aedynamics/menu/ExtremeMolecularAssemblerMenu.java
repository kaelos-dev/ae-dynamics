package net.kaelos.aedynamics.menu;

import appeng.menu.AEBaseMenu;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.interfaces.IProgressProvider;
import appeng.menu.slot.OutputSlot;
import appeng.menu.slot.RestrictedInputSlot;
import net.kaelos.aedynamics.entity.crafting.ExtremeMolecularAssemblerBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class ExtremeMolecularAssemblerMenu extends AEBaseMenu implements IProgressProvider {
    public static final MenuType<ExtremeMolecularAssemblerMenu> TYPE = MenuTypeBuilder
            .create(ExtremeMolecularAssemblerMenu::new, ExtremeMolecularAssemblerBlockEntity.class)
            .build("extreme_molecular_assembler");

    private final ExtremeMolecularAssemblerBlockEntity assembler;

    @GuiSync(4)
    public int craftProgress = 0;

    public ExtremeMolecularAssemblerMenu(int id, Inventory playerInventory, ExtremeMolecularAssemblerBlockEntity host) {
        super(TYPE, id, playerInventory, host);
        this.assembler = host;
        this.createPlayerInventorySlots(playerInventory);

        var upgrades = host.getUpgrades();
        for (int i = 0; i < upgrades.size(); i++) {
            this.addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.UPGRADES, upgrades, i), SlotSemantics.UPGRADE);
        }

        this.addSlot(new OutputSlot(host.getInternalInventory(), ExtremeMolecularAssemblerBlockEntity.OUTPUT_SLOT, null), SlotSemantics.MACHINE_OUTPUT);
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide()) {
            this.craftProgress = this.assembler.getCraftingProgress();
        }
        super.broadcastChanges();
    }

    @Override
    public int getCurrentProgress() {
        return this.craftProgress;
    }

    @Override
    public int getMaxProgress() {
        return 100;
    }
}
