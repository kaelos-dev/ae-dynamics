package net.kaelos.aedynamics.menu;

import appeng.api.inventories.InternalInventory;
import appeng.core.definitions.AEItems;
import appeng.menu.AEBaseMenu;
import appeng.menu.SlotSemantics;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.slot.AppEngSlot;
import appeng.menu.slot.FakeSlot;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import net.kaelos.aedynamics.compat.avaritia.ExtremeRecipeHelper;
import net.kaelos.aedynamics.definitions.ModItems;
import net.kaelos.aedynamics.entity.part.ExtremePatternTerminalPart;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

import java.util.Optional;

public class ExtremePatternTerminalMenu extends AEBaseMenu {
    public static final MenuType<ExtremePatternTerminalMenu> TYPE = MenuTypeBuilder
            .create(ExtremePatternTerminalMenu::new, ExtremePatternTerminalPart.class)
            .build("extreme_pattern_terminal");

    private static final String ACTION_ENCODE = "encode";
    private static final String ACTION_CLEAR = "clear";

    private final ExtremePatternTerminalPart host;
    private final AppEngInternalInventory previewInv = new AppEngInternalInventory(new InternalInventoryHost() {
        @Override
        public void saveChanges() {}

        @Override
        public void onChangeInventory(InternalInventory inv, int slot) {}

        @Override
        public boolean isClientSide() {
            return ExtremePatternTerminalMenu.this.isClientSide();
        }
    }, 1);

    public ExtremePatternTerminalMenu(int id, Inventory playerInventory, ExtremePatternTerminalPart host) {
        super(TYPE, id, playerInventory, host);
        this.host = host;
        this.createPlayerInventorySlots(playerInventory);

        var grid = host.getCraftingGrid();
        for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
            this.addSlot(new FakeSlot(grid, i) {
                @Override
                public void setChanged() {
                    super.setChanged();
                    updatePreview();
                }
            }, SlotSemantics.CRAFTING_GRID);
        }

        this.addSlot(new FakeSlot(this.previewInv, 0) {
            @Override
            public boolean canSetFilterTo(ItemStack stack) {
                return false;
            }

            @Override
            public void setFilterTo(ItemStack stack) {}

            @Override
            public void increase(ItemStack stack) {}

            @Override
            public void decrease(ItemStack stack) {}
        }, SlotSemantics.CRAFTING_RESULT);

        var patternInv = host.getPatternInv();
        this.addSlot(new AppEngSlot(patternInv, 0), SlotSemantics.BLANK_PATTERN);
        this.addSlot(new AppEngSlot(patternInv, 1), SlotSemantics.ENCODED_PATTERN);

        this.registerClientAction(ACTION_ENCODE, this::encode);
        this.registerClientAction(ACTION_CLEAR, this::clear);

        updatePreview();
    }

    private Optional<Recipe<Container>> findCurrentRecipe(CraftingContainer gridContainer) {
        var grid = host.getCraftingGrid();
        for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
            gridContainer.setItem(i, grid.getStackInSlot(i));
        }
        return ExtremeRecipeHelper.findRecipe(getPlayer().level(), gridContainer);
    }

    private void updatePreview() {
        var level = getPlayer().level();
        var gridContainer = ExtremeRecipeHelper.createGridContainer();
        var match = findCurrentRecipe(gridContainer);
        if (match.isPresent()) {
            ItemStack result = match.get().assemble(gridContainer, level.registryAccess());
            this.previewInv.setItemDirect(0, result);
        } else {
            this.previewInv.setItemDirect(0, ItemStack.EMPTY);
        }
    }

    public void encode() {
        if (isClientSide()) {
            sendClientAction(ACTION_ENCODE);
            return;
        }

        var level = getPlayer().level();
        var gridContainer = ExtremeRecipeHelper.createGridContainer();
        var match = findCurrentRecipe(gridContainer);
        if (match.isEmpty()) {
            return;
        }

        ItemStack output = match.get().assemble(gridContainer, level.registryAccess());
        if (output.isEmpty()) {
            return;
        }

        var patternInv = host.getPatternInv();
        ItemStack blank = patternInv.getStackInSlot(0);
        ItemStack encodedSlot = patternInv.getStackInSlot(1);

        boolean canConsumeBlank = !blank.isEmpty()
                && (AEItems.BLANK_PATTERN.isSameAs(blank) || blank.is(ModItems.EXTREME_PATTERN.get()))
                && encodedSlot.isEmpty();

        boolean canOverwriteEncoded = encodedSlot.is(ModItems.EXTREME_PATTERN.get()) && encodedSlot.getCount() == 1;

        if (!canConsumeBlank && !canOverwriteEncoded) {
            return;
        }

        ItemStack[] inputs = new ItemStack[ExtremeRecipeHelper.GRID_SLOTS];
        var grid = host.getCraftingGrid();
        for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
            inputs[i] = grid.getStackInSlot(i);
        }

        ItemStack encoded = ModItems.EXTREME_PATTERN.get().encode(match.get().getId(), inputs, output);
        if (canConsumeBlank) {
            patternInv.extractItem(0, 1, false);
        }
        patternInv.setItemDirect(1, encoded);
    }

    public void clear() {
        if (isClientSide()) {
            sendClientAction(ACTION_CLEAR);
            return;
        }

        host.getCraftingGrid().clear();
        updatePreview();
    }

    /**
     * Populates the 9x9 pattern encoding grid from a JEI recipe transfer packet on the server.
     */
    public void setGridFromTransfer(ItemStack[] items) {
        if (isClientSide()) {
            return;
        }

        var grid = host.getCraftingGrid();
        int count = Math.min(items.length, ExtremeRecipeHelper.GRID_SLOTS);
        for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
            ItemStack stack = i < count && items[i] != null ? items[i].copy() : ItemStack.EMPTY;
            if (!stack.isEmpty()) {
                stack.setCount(1);
            }
            grid.setItemDirect(i, stack);
        }

        updatePreview();
        broadcastChanges();
    }
}
