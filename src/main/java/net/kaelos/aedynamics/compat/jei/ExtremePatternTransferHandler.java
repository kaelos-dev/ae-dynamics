package net.kaelos.aedynamics.compat.jei;

import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import net.kaelos.aedynamics.menu.ExtremePatternTerminalMenu;
import net.kaelos.aedynamics.network.ExtremePatternTransferPacket;
import net.kaelos.aedynamics.network.ModNetwork;
import net.kaelos.aedynamics.compat.avaritia.ExtremeRecipeHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class ExtremePatternTransferHandler<R> implements IRecipeTransferHandler<ExtremePatternTerminalMenu, R> {
    private final RecipeType<R> recipeType;

    public ExtremePatternTransferHandler(RecipeType<R> recipeType) {
        this.recipeType = recipeType;
    }

    @Override
    public @NotNull Class<? extends ExtremePatternTerminalMenu> getContainerClass() {
        return ExtremePatternTerminalMenu.class;
    }

    @Override
    public @NotNull Optional<MenuType<ExtremePatternTerminalMenu>> getMenuType() {
        return Optional.of(ExtremePatternTerminalMenu.TYPE);
    }

    @Override
    public @NotNull RecipeType<R> getRecipeType() {
        return recipeType;
    }

    @Override
    @Nullable
    public IRecipeTransferError transferRecipe(
            @NotNull ExtremePatternTerminalMenu container,
            @NotNull R recipe,
            @NotNull IRecipeSlotsView recipeSlots,
            @NotNull Player player,
            boolean maxTransfer,
            boolean doTransfer
    ) {
        if (!doTransfer) {
            return null;
        }

        List<IRecipeSlotView> inputSlots = recipeSlots.getSlotViews(RecipeIngredientRole.INPUT);
        ItemStack[] gridItems = new ItemStack[ExtremeRecipeHelper.GRID_SLOTS];
        Arrays.fill(gridItems, ItemStack.EMPTY);

        if (inputSlots.size() == ExtremeRecipeHelper.GRID_SLOTS) {
            for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
                gridItems[i] = extractDisplayStack(inputSlots.get(i));
            }
        } else if (!tryMapShapedRecipe(recipe, inputSlots, gridItems)) {
            int count = Math.min(inputSlots.size(), ExtremeRecipeHelper.GRID_SLOTS);
            for (int i = 0; i < count; i++) {
                gridItems[i] = extractDisplayStack(inputSlots.get(i));
            }
        }

        ModNetwork.CHANNEL.sendToServer(new ExtremePatternTransferPacket(container.containerId, gridItems));
        return null;
    }

    private static ItemStack extractDisplayStack(IRecipeSlotView slotView) {
        return slotView.getDisplayedItemStack()
                .orElseGet(() -> slotView.getItemStacks().findFirst().orElse(ItemStack.EMPTY))
                .copy();
    }

    /**
     * Mirrors Re:Avaritia's ExtremeCraftingTableCategory centering for shaped recipes smaller than 9x9
     * without introducing a compile-time dependency on Re:Avaritia classes.
     */
    private static boolean tryMapShapedRecipe(Object recipe, List<IRecipeSlotView> inputSlots, ItemStack[] gridItems) {
        if (recipe == null) {
            return false;
        }

        try {
            Method getWidth = recipe.getClass().getMethod("getWidth");
            Method getHeight = recipe.getClass().getMethod("getHeight");
            if (getWidth.getReturnType() != int.class || getHeight.getReturnType() != int.class) {
                return false;
            }

            int width = (int) getWidth.invoke(recipe);
            int height = (int) getHeight.invoke(recipe);
            if (width <= 0 || height <= 0 || width > 9 || height > 9 || width * height != inputSlots.size()) {
                return false;
            }

            int offsetY = Math.floorDiv(9 - height, 2);
            int offsetX = Math.floorDiv(9 - width, 2);
            for (int r = 0; r < height; r++) {
                for (int c = 0; c < width; c++) {
                    int targetIdx = (offsetY + r) * 9 + (offsetX + c);
                    gridItems[targetIdx] = extractDisplayStack(inputSlots.get(r * width + c));
                }
            }

            return true;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
