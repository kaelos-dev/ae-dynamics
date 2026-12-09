package net.kaelos.aedynamics.menu;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEItemKey;
import appeng.core.definitions.AEItems;
import appeng.menu.AEBaseMenu;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.ClientActionKey;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.slot.AppEngSlot;
import appeng.menu.slot.FakeSlot;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.compat.avaritia.ExtremeRecipeHelper;
import net.kaelos.aedynamics.crafting.pattern.ExtremePatternDetails;
import net.kaelos.aedynamics.definitions.ModItems;
import net.kaelos.aedynamics.entity.part.terminal.ExtremePatternTerminalPart;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Optional;

public class ExtremePatternTerminalMenu extends AEBaseMenu {
    public static final MenuType<ExtremePatternTerminalMenu> TYPE = MenuTypeBuilder
            .create(ExtremePatternTerminalMenu::new, ExtremePatternTerminalPart.class)
            .buildUnregistered(Identifier.fromNamespaceAndPath(AED.MOD_ID, "extreme_pattern_terminal"));

    private static final ClientActionKey<Void> ACTION_ENCODE = new ClientActionKey<>("encode");
    private static final ClientActionKey<Void> ACTION_CLEAR = new ClientActionKey<>("clear");

    private final ExtremePatternTerminalPart host;
    private final AppEngInternalInventory previewInv = new AppEngInternalInventory(new InternalInventoryHost() {
        @Override
        public void saveChangedInventory(AppEngInternalInventory inv) {}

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

        this.addSlot(new AppEngSlot(this.previewInv, 0) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return false;
            }
        }, SlotSemantics.CRAFTING_RESULT);

        var patternInv = host.getPatternInv();
        this.addSlot(new AppEngSlot(patternInv, 0), SlotSemantics.BLANK_PATTERN);
        this.addSlot(new AppEngSlot(patternInv, 1) {
            @Override
            public void setChanged() {
                super.setChanged();
                loadPatternIntoGrid();
            }
        }, SlotSemantics.ENCODED_PATTERN);

        this.registerClientAction(ACTION_ENCODE, this::encode);
        this.registerClientAction(ACTION_CLEAR, this::clear);

        updatePreview();
    }

    private Optional<RecipeHolder<Recipe<CraftingInput>>> findCurrentRecipe(CraftingContainer gridContainer) {
        var grid = host.getCraftingGrid();
        for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
            gridContainer.setItem(i, grid.getStackInSlot(i));
        }
        return ExtremeRecipeHelper.findRecipe(getPlayer().level(), gridContainer);
    }

    private void updatePreview() {
        if (isClientSide()) {
            return;
        }

        var level = getPlayer().level();
        var gridContainer = ExtremeRecipeHelper.createGridContainer();
        var match = findCurrentRecipe(gridContainer);
        if (match.isPresent()) {
            ItemStack result = ExtremeRecipeHelper.assembleRecipe(match.get().value(), gridContainer, level);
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

        ItemStack output = ExtremeRecipeHelper.assembleRecipe(match.get().value(), gridContainer, level);
        if (output.isEmpty()) {
            return;
        }

        var patternInv = host.getPatternInv();
        ItemStack blank = patternInv.getStackInSlot(0);
        ItemStack encodedSlot = patternInv.getStackInSlot(1);

        boolean canConsumeBlank = !blank.isEmpty()
                && (AEItems.BLANK_PATTERN.is(blank) || blank.is(ModItems.EXTREME_PATTERN.get()))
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

        ItemStack encoded = ModItems.EXTREME_PATTERN.get().encode(match.get().id().identifier(), inputs, output, level.registryAccess());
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

    private void loadPatternIntoGrid() {
        if (isClientSide()) {
            return;
        }

        ItemStack encoded = host.getPatternInv().getStackInSlot(1);
        if (!encoded.is(ModItems.EXTREME_PATTERN.get())) {
            return;
        }

        var details = PatternDetailsHelper.decodePattern(encoded, getPlayer().level());
        if (!(details instanceof ExtremePatternDetails extreme)) {
            return;
        }

        var grid = host.getCraftingGrid();
        grid.clear();
        var inputs = extreme.getInputs();
        for (int i = 0; i < inputs.length; i++) {
            int slot = extreme.getInputSlot(i);
            var possible = inputs[i].getPossibleInputs();
            if (possible.length > 0 && possible[0].what() instanceof AEItemKey itemKey) {
                grid.setItemDirect(slot, itemKey.toStack(1));
            }
        }

        updatePreview();
        broadcastChanges();
    }
}
