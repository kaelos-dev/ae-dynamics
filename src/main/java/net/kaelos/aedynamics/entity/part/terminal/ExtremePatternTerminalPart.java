package net.kaelos.aedynamics.entity.part.terminal;

import appeng.api.inventories.InternalInventory;
import appeng.api.networking.GridFlags;
import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartItem;
import appeng.core.definitions.AEItems;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.parts.AEBasePart;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import appeng.util.inv.filter.IAEItemFilter;
import net.kaelos.aedynamics.compat.avaritia.ExtremeRecipeHelper;
import net.kaelos.aedynamics.definitions.ModItems;
import net.kaelos.aedynamics.menu.ExtremePatternTerminalMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ExtremePatternTerminalPart extends AEBasePart implements InternalInventoryHost {
    private final AppEngInternalInventory craftingGrid = new AppEngInternalInventory(this, ExtremeRecipeHelper.GRID_SLOTS, 1);
    private final AppEngInternalInventory patternInv = new AppEngInternalInventory(this, 2);

    public ExtremePatternTerminalPart(IPartItem<?> partItem) {
        super(partItem);
        this.getMainNode().setFlags(GridFlags.REQUIRE_CHANNEL);

        this.patternInv.setFilter(new IAEItemFilter() {
            @Override
            public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                if (slot == 0) {
                    return AEItems.BLANK_PATTERN.is(stack) || stack.is(ModItems.EXTREME_PATTERN.get());
                }
                if (slot == 1) {
                    return stack.is(ModItems.EXTREME_PATTERN.get());
                }
                return false;
            }
        });
    }

    public AppEngInternalInventory getCraftingGrid() {
        return this.craftingGrid;
    }

    public AppEngInternalInventory getPatternInv() {
        return this.patternInv;
    }

    @Override
    public void getBoxes(IPartCollisionHelper bch) {
        bch.addBox(2, 2, 14, 14, 14, 16);
        bch.addBox(4, 4, 13, 12, 12, 14);
    }

    @Override
    public boolean onUseWithoutItem(Player player, Vec3 pos) {
        if (!super.onUseWithoutItem(player, pos)) {
            if (!player.level().isClientSide()) {
                MenuOpener.open(ExtremePatternTerminalMenu.TYPE, player, MenuLocators.forPart(this));
            }
        }
        return true;
    }

    @Override
    public void readFromNBT(ValueInput data) {
        super.readFromNBT(data);
        this.craftingGrid.readFromNBT(data, "craftingGrid");
        this.patternInv.readFromNBT(data, "patterns");
    }

    @Override
    public void writeToNBT(ValueOutput data) {
        super.writeToNBT(data);
        this.craftingGrid.writeToNBT(data, "craftingGrid");
        this.patternInv.writeToNBT(data, "patterns");
    }

    @Override
    public void addAdditionalDrops(List<ItemStack> drops, boolean wrenched) {
        super.addAdditionalDrops(drops, wrenched);
        for (ItemStack stack : this.patternInv) {
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }
    }

    @Override
    public void clearContent() {
        super.clearContent();
        this.craftingGrid.clear();
        this.patternInv.clear();
    }

    public void saveChanges() {
        getHost().markForSave();
    }

    @Override
    public void saveChangedInventory(AppEngInternalInventory inv) {
        saveChanges();
    }
}
