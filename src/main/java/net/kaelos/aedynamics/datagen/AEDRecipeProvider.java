package net.kaelos.aedynamics.datagen;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.recipes.handlers.ChargerRecipeBuilder;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipeBuilder;
import appeng.recipes.transform.TransformCircumstance;
import appeng.recipes.transform.TransformRecipeBuilder;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.definitions.ModItems;
import net.kaelos.aedynamics.util.ModTags;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Consumer;

public class AEDRecipeProvider extends RecipeProvider {
    public AEDRecipeProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> consumer) {
        chargerRecipes(consumer);
        transformRecipes(consumer);
        inscriberRecipes(consumer);
        shapedRecipes(consumer);
        shapelessRecipes(consumer);
    }

    private void chargerRecipes(Consumer<FinishedRecipe> consumer) {
        ChargerRecipeBuilder.charge(
                consumer,
                recipeId("charger/empiritic_crystal"),
                AEItems.FLUIX_CRYSTAL,
                ModItems.EMPIRITIC_CRYSTAL.get()
        );
    }

    private void transformRecipes(Consumer<FinishedRecipe> consumer) {
        TransformRecipeBuilder.transform(
                consumer,
                recipeId("transform/electrite_dust"),
                ModItems.ELECTRITE_DUST.get(),
                2,
                TransformCircumstance.fluid(FluidTags.WATER),
                ModItems.EMPIRITIC_DUST.get(),
                Items.REDSTONE,
                Items.GLOWSTONE_DUST,
                AEItems.CERTUS_QUARTZ_DUST
        );
    }

    private void inscriberRecipes(Consumer<FinishedRecipe> consumer) {
        InscriberRecipeBuilder.inscribe(ModTags.Items.EMPIRITIC_CRYSTAL, ModItems.EMPIRITIC_DUST.get(), 1)
                .setMode(InscriberProcessType.INSCRIBE)
                .save(consumer, recipeId("inscriber/empiritic_dust"));

        InscriberRecipeBuilder.inscribe(ModItems.EMPIRITIC_CRYSTAL.get(), ModItems.PRINTED_EMPIRITIC_PROCESSOR.get(), 1)
                .setTop(Ingredient.of(AEItems.CALCULATION_PROCESSOR_PRESS))
                .setMode(InscriberProcessType.INSCRIBE)
                .save(consumer, recipeId("inscriber/printed_empiritic_processor"));

        InscriberRecipeBuilder.inscribe(ModItems.ELECTRITE_DUST.get(), ModItems.EMPIRITIC_PROCESSOR.get(), 1)
                .setTop(Ingredient.of(ModItems.PRINTED_EMPIRITIC_PROCESSOR.get()))
                .setBottom(Ingredient.of(AEItems.SILICON_PRINT))
                .setMode(InscriberProcessType.PRESS)
                .save(consumer, recipeId("inscriber/empiritic_processor"));

        InscriberRecipeBuilder.inscribe(Items.IRON_INGOT, ModItems.ELECTRITE_INGOT.get(), 1)
                .setTop(Ingredient.of(ModItems.EMPIRITIC_DUST.get()))
                .setBottom(Ingredient.of(ModItems.ELECTRITE_DUST.get()))
                .setMode(InscriberProcessType.PRESS)
                .save(consumer, recipeId("inscriber/electrite_ingot"));

        InscriberRecipeBuilder.inscribe(AEItems.CAPACITY_CARD, ModItems.EXPANSION_CARD.get(), 1)
                .setTop(Ingredient.of(ModItems.EMPIRITIC_CRYSTAL.get()))
                .setBottom(Ingredient.of(ModItems.EMPIRITIC_PROCESSOR.get()))
                .setMode(InscriberProcessType.PRESS)
                .save(consumer, recipeId("inscriber/expansion_card"));

        InscriberRecipeBuilder.inscribe(ModItems.ADVANCED_SPEED_CARD.get(), ModItems.MOLECULAR_STACK_CARD.get(), 1)
                .setTop(Ingredient.of(ModItems.EMPIRITIC_PROCESSOR.get()))
                .setBottom(Ingredient.of(ModItems.CELL_COMPONENT_16384K.get()))
                .setMode(InscriberProcessType.INSCRIBE)
                .save(consumer, recipeId("inscriber/molecular_stack_card"));
    }

    private void shapedRecipes(Consumer<FinishedRecipe> consumer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ADVANCED_CRAFTING_UNIT.get())
                .pattern("ABA")
                .pattern("DCE")
                .pattern("ABA")
                .define('A', ModItems.ELECTRITE_INGOT.get())
                .define('B', ModItems.EMPIRITIC_PROCESSOR.get())
                .define('C', AEBlocks.CRAFTING_UNIT)
                .define('D', ModItems.EMPIRITIC_DUST.get())
                .define('E', ModItems.ELECTRITE_DUST.get())
                .unlockedBy("has_electrite_ingot", has(ModItems.ELECTRITE_INGOT.get()))
                .save(consumer, recipeId("shaped/advanced_crafting_unit"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ADVANCED_ITEM_CELL_HOUSING.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("DDD")
                .define('A', AEBlocks.QUARTZ_GLASS)
                .define('B', ModItems.ELECTRITE_DUST.get())
                .define('C', AEItems.ITEM_CELL_HOUSING)
                .define('D', ModItems.ELECTRITE_INGOT.get())
                .unlockedBy("has_electrite_ingot", has(ModItems.ELECTRITE_INGOT.get()))
                .save(consumer, recipeId("shaped/advanced_item_cell_housing"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ADVANCED_PATTERN_PROVIDER.get())
                .pattern("ABA")
                .pattern("CDC")
                .pattern("ABA")
                .define('A', ModItems.ELECTRITE_INGOT.get())
                .define('B', ModItems.EMPIRITIC_PROCESSOR.get())
                .define('C', ModItems.EMPIRITIC_DUST.get())
                .define('D', AEBlocks.PATTERN_PROVIDER)
                .unlockedBy("has_empiritic_processor", has(ModItems.EMPIRITIC_PROCESSOR.get()))
                .save(consumer, recipeId("shaped/advanced_pattern_provider"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ADVANCED_SPEED_CARD.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .define('A', AEItems.SPEED_CARD)
                .define('B', ModItems.ELECTRITE_INGOT.get())
                .define('C', ModItems.EMPIRITIC_PROCESSOR.get())
                .unlockedBy("has_empiritic_processor", has(ModItems.EMPIRITIC_PROCESSOR.get()))
                .save(consumer, recipeId("shaped/advanced_speed_card"));

        cellComponent(consumer, ModItems.CELL_COMPONENT_1024K.get(), AEItems.CELL_COMPONENT_256K);
        cellComponent(consumer, ModItems.CELL_COMPONENT_4096K.get(), ModItems.CELL_COMPONENT_1024K.get());
        cellComponent(consumer, ModItems.CELL_COMPONENT_16384K.get(), ModItems.CELL_COMPONENT_4096K.get());
        cellComponent(consumer, ModItems.CELL_COMPONENT_65536K.get(), ModItems.CELL_COMPONENT_16384K.get());
        cellComponent(consumer, ModItems.CELL_COMPONENT_262144K.get(), ModItems.CELL_COMPONENT_65536K.get());
    }

    private void shapelessRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ADVANCED_PATTERN_PROVIDER.get())
                .requires(ModBlocks.ADVANCED_PATTERN_PROVIDER.get())
                .unlockedBy("has_advanced_pattern_provider", has(ModBlocks.ADVANCED_PATTERN_PROVIDER.get()))
                .save(consumer, recipeId("shapeless/advanced_pattern_provider_part"));

        craftingStorage(consumer, ModBlocks.CRAFTING_STORAGE_1024K.get(), ModItems.CELL_COMPONENT_1024K.get());
        craftingStorage(consumer, ModBlocks.CRAFTING_STORAGE_4096K.get(), ModItems.CELL_COMPONENT_4096K.get());
        craftingStorage(consumer, ModBlocks.CRAFTING_STORAGE_16384K.get(), ModItems.CELL_COMPONENT_16384K.get());
        craftingStorage(consumer, ModBlocks.CRAFTING_STORAGE_65536K.get(), ModItems.CELL_COMPONENT_65536K.get());
        craftingStorage(consumer, ModBlocks.CRAFTING_STORAGE_262144K.get(), ModItems.CELL_COMPONENT_262144K.get());

        itemStorageCell(consumer, ModItems.ITEM_STORAGE_CELL_1024K.get(), ModItems.CELL_COMPONENT_1024K.get());
        itemStorageCell(consumer, ModItems.ITEM_STORAGE_CELL_4096K.get(), ModItems.CELL_COMPONENT_4096K.get());
        itemStorageCell(consumer, ModItems.ITEM_STORAGE_CELL_16384K.get(), ModItems.CELL_COMPONENT_16384K.get());
        itemStorageCell(consumer, ModItems.ITEM_STORAGE_CELL_65536K.get(), ModItems.CELL_COMPONENT_65536K.get());
        itemStorageCell(consumer, ModItems.ITEM_STORAGE_CELL_262144K.get(), ModItems.CELL_COMPONENT_262144K.get());
    }

    private void cellComponent(Consumer<FinishedRecipe> consumer, ItemLike result, ItemLike previousComponent) {
        String name = Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(result.asItem())).getPath();
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .pattern("ABA")
                .pattern("CDC")
                .pattern("ACA")
                .define('A', ModItems.ELECTRITE_DUST.get())
                .define('B', ModItems.EMPIRITIC_PROCESSOR.get())
                .define('C', previousComponent)
                .define('D', AEBlocks.QUARTZ_GLASS)
                .unlockedBy("has_previous_component", has(previousComponent))
                .save(consumer, recipeId("shaped/" + name));
    }

    private void craftingStorage(Consumer<FinishedRecipe> consumer, ItemLike result, ItemLike component) {
        String name = Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(result.asItem())).getPath();
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
                .requires(ModBlocks.ADVANCED_CRAFTING_UNIT.get())
                .requires(component)
                .unlockedBy("has_component", has(component))
                .save(consumer, recipeId("shapeless/" + name));
    }

    private void itemStorageCell(Consumer<FinishedRecipe> consumer, ItemLike result, ItemLike component) {
        String name = Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(result.asItem())).getPath();
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
                .requires(ModItems.ADVANCED_ITEM_CELL_HOUSING.get())
                .requires(component)
                .unlockedBy("has_component", has(component))
                .save(consumer, recipeId("shapeless/" + name));
    }

    private static ResourceLocation recipeId(String path) {
        return ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, path);
    }
}
