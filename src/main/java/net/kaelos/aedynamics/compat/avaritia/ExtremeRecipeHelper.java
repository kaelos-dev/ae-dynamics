package net.kaelos.aedynamics.compat.avaritia;

import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ExtremeRecipeHelper {
    public static final int GRID_SIZE = 9;
    public static final int GRID_SLOTS = GRID_SIZE * GRID_SIZE;
    private static final String AVARITIA_MOD_ID = "avaritia";
    private static final int[] AVARITIA_TIERS = {4, 3, 2, 1};

    private static boolean tierInputResolved = false;
    @Nullable private static Method tierInputOfMethod = null;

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

    public static CraftingInput createCraftingInput(CraftingContainer grid, int tier) {
        if (!tierInputResolved) {
            tierInputResolved = true;
            try {
                Class<?> tierInputClass = Class.forName("committee.nova.mods.avaritia.api.common.crafting.TierInput");
                tierInputOfMethod = tierInputClass.getMethod("of", int.class, int.class, List.class, int.class);
            } catch (ReflectiveOperationException ignored) {
                tierInputOfMethod = null;
            }
        }

        if (tierInputOfMethod != null) {
            try {
                List<ItemStack> items = new ArrayList<>(GRID_SLOTS);
                for (int i = 0; i < GRID_SLOTS; i++) {
                    items.add(grid.getItem(i));
                }
                return (CraftingInput) tierInputOfMethod.invoke(null, GRID_SIZE, GRID_SIZE, items, tier);
            } catch (ReflectiveOperationException ignored) {
                // Fall back to vanilla CraftingInput
            }
        }

        return grid.asCraftInput();
    }

    public static ItemStack assembleRecipe(Recipe<CraftingInput> recipe, CraftingContainer grid, Level level) {
        for (int tier : AVARITIA_TIERS) {
            CraftingInput input = createCraftingInput(grid, tier);
            if (recipe.matches(input, level)) {
                return recipe.assemble(input);
            }

            if (tierInputOfMethod == null) {
                break;
            }
        }

        return ItemStack.EMPTY;
    }

    public static NonNullList<ItemStack> getRemainingItems(Recipe<CraftingInput> recipe, CraftingContainer grid) {
        if (recipe instanceof CraftingRecipe craftingRecipe) {
            return craftingRecipe.getRemainingItems(createCraftingInput(grid, 4));
        }
        return NonNullList.withSize(grid.getContainerSize(), ItemStack.EMPTY);
    }

    private static boolean isExtremeTableRecipeType(@Nullable Identifier id) {
        return id != null
                && AVARITIA_MOD_ID.equals(id.getNamespace())
                && ("crafting_table_recipe".equals(id.getPath()) || id.getPath().contains("extreme_craft"));
    }

    @SuppressWarnings("unchecked")
    public static List<RecipeType<Recipe<CraftingInput>>> getExtremeRecipeTypes() {
        List<RecipeType<Recipe<CraftingInput>>> types = new ArrayList<>();
        for (var entry : BuiltInRegistries.RECIPE_TYPE.entrySet()) {
            Identifier id = entry.getKey().identifier();
            if (isExtremeTableRecipeType(id)) {
                types.add((RecipeType<Recipe<CraftingInput>>) entry.getValue());
            }
        }
        return types;
    }

    public static Optional<RecipeHolder<Recipe<CraftingInput>>> findRecipe(@Nullable Level level, CraftingContainer grid) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return Optional.empty();
        }

        var recipeManager = serverLevel.recipeAccess();
        var types = getExtremeRecipeTypes();
        if (types.isEmpty()) {
            return Optional.empty();
        }

        for (int tier : AVARITIA_TIERS) {
            CraftingInput input = createCraftingInput(grid, tier);
            for (var type : types) {
                var match = recipeManager.getRecipeFor(type, input, serverLevel);
                if (match.isPresent()) {
                    return match;
                }
            }

            if (tierInputOfMethod == null) {
                break;
            }
        }

        return Optional.empty();
    }

    @SuppressWarnings("unchecked")
    public static Optional<Recipe<CraftingInput>> findRecipeById(@Nullable Level level, @Nullable Identifier recipeId) {
        if (!(level instanceof ServerLevel serverLevel) || recipeId == null) {
            return Optional.empty();
        }

        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, recipeId);
        return serverLevel.recipeAccess().byKey(key)
                .map(RecipeHolder::value)
                .filter(recipe -> isExtremeTableRecipeType(BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType())))
                .map(recipe -> (Recipe<CraftingInput>) recipe);
    }
}
