package net.kaelos.aedynamics.entity.part.terminal;

import appeng.api.inventories.InternalInventory;
import appeng.api.networking.GridFlags;
import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.core.AppEng;
import appeng.core.definitions.AEItems;
import appeng.items.parts.PartModels;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.parts.AEBasePart;
import appeng.parts.PartModel;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import appeng.util.inv.filter.IAEItemFilter;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.compat.avaritia.ExtremeRecipeHelper;
import net.kaelos.aedynamics.definitions.ModItems;
import net.kaelos.aedynamics.menu.ExtremePatternTerminalMenu;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ExtremePatternTerminalPart extends AEBasePart implements InternalInventoryHost {
    public static final ResourceLocation MODEL_BASE = ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "part/extreme_pattern_terminal_base");
    public static final ResourceLocation MODEL_OFF = ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "part/extreme_pattern_terminal_off");
    public static final ResourceLocation MODEL_ON = ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "part/extreme_pattern_terminal_on");

    @PartModels
    public static final IPartModel MODELS_OFF = new PartModel(MODEL_BASE, MODEL_OFF, AppEng.makeId("part/display_status_off"));

    @PartModels
    public static final IPartModel MODELS_ON = new PartModel(MODEL_BASE, MODEL_ON, AppEng.makeId("part/display_status_on"));

    @PartModels
    public static final IPartModel MODELS_HAS_CHANNEL = new PartModel(MODEL_BASE, MODEL_ON, AppEng.makeId("part/display_status_has_channel"));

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
    public IPartModel getStaticModels() {
        if (this.isActive() && this.isPowered()) {
            return MODELS_HAS_CHANNEL;
        } else if (this.isPowered()) {
            return MODELS_ON;
        } else {
            return MODELS_OFF;
        }
    }

    @Override
    public void readFromNBT(CompoundTag data, HolderLookup.Provider registries) {
        super.readFromNBT(data, registries);
        this.craftingGrid.readFromNBT(data, "craftingGrid", registries);
        this.patternInv.readFromNBT(data, "patterns", registries);
    }

    @Override
    public void writeToNBT(CompoundTag data, HolderLookup.Provider registries) {
        super.writeToNBT(data, registries);
        this.craftingGrid.writeToNBT(data, "craftingGrid", registries);
        this.patternInv.writeToNBT(data, "patterns", registries);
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
