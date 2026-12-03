package net.kaelos.aedynamics.compat.avaritia;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ExtremeRecipeHelper {
    public static final int GRID_SIZE = 9;
    public static final int GRID_SLOTS = GRID_SIZE * GRID_SIZE;
    private static final String AVARITIA_MOD_ID = "avaritia";

    private ExtremeRecipeHelper() {}

    public static CraftingContainer createGridContainer() {
        return new TransientCraftingContainer(new AbstractContainerMenu(null, -1) {
            @Override
            public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
                return ItemStack.EMPTY;
            }

            @Override
            public boolean stillValid(@NotNull Player player) {
                return false;
            }
        }, GRID_SIZE, GRID_SIZE);
    }

    private static boolean isExtremeTableRecipeType(@Nullable ResourceLocation id) {
        return id != null
                && AVARITIA_MOD_ID.equals(id.getNamespace())
                && ("crafting_table_recipe".equals(id.getPath()) || id.getPath().contains("extreme_craft"));
    }

    @SuppressWarnings("unchecked")
    public static List<RecipeType<Recipe<Container>>> getExtremeRecipeTypes() {
        List<RecipeType<Recipe<Container>>> types = new ArrayList<>();
        for (var entry : ForgeRegistries.RECIPE_TYPES.getEntries()) {
            ResourceLocation id = entry.getKey().location();
            if (isExtremeTableRecipeType(id)) {
                types.add((RecipeType<Recipe<Container>>) entry.getValue());
            }
        }
        return types;
    }

    public static Optional<Recipe<Container>> findRecipe(@Nullable Level level, CraftingContainer grid) {
        if (level == null) {
            return Optional.empty();
        }

        var recipeManager = level.getRecipeManager();
        for (var type : getExtremeRecipeTypes()) {
            var match = recipeManager.getRecipeFor(type, grid, level);
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    @SuppressWarnings("unchecked")
    public static Optional<Recipe<Container>> findRecipeById(@Nullable Level level, @Nullable ResourceLocation recipeId) {
        if (level == null || recipeId == null) {
            return Optional.empty();
        }

        return level.getRecipeManager().byKey(recipeId)
                .filter(recipe -> isExtremeTableRecipeType(ForgeRegistries.RECIPE_TYPES.getKey(recipe.getType())))
                .map(recipe -> (Recipe<Container>) recipe);
    }
}
