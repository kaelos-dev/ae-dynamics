package net.kaelos.aedynamics.datagen;

import appeng.api.util.AEColor;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipeBuilder;
import appeng.recipes.transform.TransformCircumstance;
import appeng.recipes.transform.TransformRecipeBuilder;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {
    protected ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected @NotNull RecipeProvider createRecipeProvider(HolderLookup.@NotNull Provider registries, @NotNull RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public @NotNull String getName() {
            return "AE Dynamics Recipes";
        }
    }

    @Override
    protected void buildRecipes() {
        RecipeOutput consumer = this.output;
        buildMaterialRecipes(consumer);
        buildCardRecipes(consumer);
        buildCellRecipes(consumer);
        buildCraftingUnitRecipes(consumer);
        buildMachineRecipes(consumer);
    }

    private void buildMaterialRecipes(RecipeOutput consumer) {
        // 2x Fluix Dust + 1x Redstone + 1x Glowstone Dust -> 2x Electrite Dust
        shapeless(RecipeCategory.MISC, ModItems.ELECTRITE_DUST.get(), 2)
                .requires(AEItems.FLUIX_DUST, 2)
                .requires(Items.REDSTONE)
                .requires(Items.GLOWSTONE_DUST)
                .unlockedBy("has_fluix_dust", has(AEItems.FLUIX_DUST))
                .save(consumer, key("materials/electrite_dust"));

        // 1x Electrite Dust + 1x Iron Ingot -> 1x Electrite Ingot (Inscriber)
        InscriberRecipeBuilder.inscribe(ModItems.ELECTRITE_DUST.get(), ModItems.ELECTRITE_INGOT.get(), 1)
                .setTop(Ingredient.of(Items.IRON_INGOT))
                .setMode(InscriberProcessType.PRESS)
                .save(consumer, id("inscriber/electrite_ingot"));

        // 2x Ender Dust + 2x Fluix Dust + 1x Nether Quartz -> 2x Quantum Dust
        shapeless(RecipeCategory.MISC, ModItems.QUANTUM_DUST.get(), 2)
                .requires(AEItems.ENDER_DUST, 2)
                .requires(AEItems.FLUIX_DUST, 2)
                .requires(Items.QUARTZ)
                .unlockedBy("has_ender_dust", has(AEItems.ENDER_DUST))
                .save(consumer, key("materials/quantum_dust"));

        // 1x Electrite Ingot + 1x Quantum Dust + 1x Netherite Scrap -> 2x Quantum-Electrite Alloy (Inscriber)
        InscriberRecipeBuilder.inscribe(ModItems.QUANTUM_DUST.get(), ModItems.QUANTUM_ELECTRITE_ALLOY.get(), 2)
                .setTop(Ingredient.of(ModItems.ELECTRITE_INGOT.get()))
                .setBottom(Ingredient.of(Items.NETHERITE_SCRAP))
                .setMode(InscriberProcessType.PRESS)
                .save(consumer, id("inscriber/quantum_electrite_alloy"));

        // Charged Certus Quartz + Quantum Dust + Electrite Dust -> 2x Empiritic Crystal (in water)
        TransformRecipeBuilder.transform(
                consumer,
                id("transform/empiritic_crystal"),
                ModItems.EMPIRITIC_CRYSTAL.get(),
                2,
                TransformCircumstance.fluid(FluidTags.WATER),
                AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED,
                ModItems.QUANTUM_DUST.get(),
                ModItems.ELECTRITE_DUST.get()
        );

        // Empiritic Crystal + Calculation Press -> Printed Empiritic Circuit (Inscriber)
        InscriberRecipeBuilder.inscribe(ModItems.EMPIRITIC_CRYSTAL.get(), ModItems.PRINTED_EMPIRITIC_CIRCUIT.get(), 1)
                .setTop(Ingredient.of(AEItems.CALCULATION_PROCESSOR_PRESS))
                .setMode(InscriberProcessType.INSCRIBE)
                .save(consumer, id("inscriber/printed_empiritic_circuit"));

        // Printed Empiritic Circuit + Electrite Dust + Printed Silicon -> Empiritic Processor (Inscriber)
        InscriberRecipeBuilder.inscribe(ModItems.ELECTRITE_DUST.get(), ModItems.EMPIRITIC_PROCESSOR.get(), 1)
                .setTop(Ingredient.of(ModItems.PRINTED_EMPIRITIC_CIRCUIT.get()))
                .setBottom(Ingredient.of(AEItems.SILICON_PRINT))
                .setMode(InscriberProcessType.PRESS)
                .save(consumer, id("inscriber/empiritic_processor"));

        // Central Core: 4x Quantum-Electrite Alloy + 4x Empiritic Processor + 1x Singularity
        shaped(RecipeCategory.MISC, ModItems.CENTRAL_CORE.get())
                .pattern("APA")
                .pattern("PSP")
                .pattern("APA")
                .define('A', ModItems.QUANTUM_ELECTRITE_ALLOY.get())
                .define('P', ModItems.EMPIRITIC_PROCESSOR.get())
                .define('S', AEItems.SINGULARITY)
                .unlockedBy("has_empiritic_processor", has(ModItems.EMPIRITIC_PROCESSOR.get()))
                .save(consumer, key("materials/central_core"));
    }

    private void buildCardRecipes(RecipeOutput consumer) {
        shaped(RecipeCategory.MISC, ModItems.EMPIRITIC_CARD.get())
                .pattern("EP ")
                .pattern("EC ")
                .pattern("   ")
                .define('E', ModItems.ELECTRITE_INGOT.get())
                .define('P', ModItems.EMPIRITIC_PROCESSOR.get())
                .define('C', AEItems.ADVANCED_CARD)
                .unlockedBy("has_empiritic_processor", has(ModItems.EMPIRITIC_PROCESSOR.get()))
                .save(consumer, key("cards/empiritic_card"));

        shapeless(RecipeCategory.MISC, ModItems.EXPANSION_CARD.get())
                .requires(ModItems.EMPIRITIC_CARD.get())
                .requires(AEItems.CAPACITY_CARD)
                .requires(ModItems.EMPIRITIC_CRYSTAL.get(), 2)
                .unlockedBy("has_empiritic_card", has(ModItems.EMPIRITIC_CARD.get()))
                .save(consumer, key("cards/expansion_card"));

        shaped(RecipeCategory.MISC, ModItems.MOLECULAR_STACK_CARD.get())
                .pattern("ASA")
                .pattern("ECE")
                .pattern("ASA")
                .define('A', ModItems.QUANTUM_ELECTRITE_ALLOY.get())
                .define('S', AEItems.SPEED_CARD)
                .define('E', ModItems.EMPIRITIC_CARD.get())
                .define('C', ModItems.CENTRAL_CORE.get())
                .unlockedBy("has_central_core", has(ModItems.CENTRAL_CORE.get()))
                .save(consumer, key("cards/molecular_stack_card"));

        shaped(RecipeCategory.MISC, ModItems.QUANTUM_SPEED_CARD.get())
                .pattern("SPS")
                .pattern("ECE")
                .pattern("SPS")
                .define('S', AEItems.SPEED_CARD)
                .define('P', ModItems.EMPIRITIC_PROCESSOR.get())
                .define('E', ModItems.EMPIRITIC_CARD.get())
                .define('C', ModItems.CENTRAL_CORE.get())
                .unlockedBy("has_central_core", has(ModItems.CENTRAL_CORE.get()))
                .save(consumer, key("cards/quantum_speed_card"));
    }

    private void buildCellRecipes(RecipeOutput consumer) {
        // Cell Housings
        shaped(RecipeCategory.MISC, ModItems.ADVANCED_ITEM_CELL_HOUSING.get())
                .pattern("GQG")
                .pattern("Q Q")
                .pattern("EEE")
                .define('G', AEBlocks.QUARTZ_GLASS)
                .define('Q', ModItems.QUANTUM_DUST.get())
                .define('E', ModItems.ELECTRITE_INGOT.get())
                .unlockedBy("has_electrite_ingot", has(ModItems.ELECTRITE_INGOT.get()))
                .save(consumer, key("cells/advanced_item_cell_housing"));

        shaped(RecipeCategory.MISC, ModItems.ADVANCED_FLUID_CELL_HOUSING.get())
                .pattern("GQG")
                .pattern("C C")
                .pattern("ECE")
                .define('G', AEBlocks.QUARTZ_GLASS)
                .define('Q', ModItems.QUANTUM_DUST.get())
                .define('C', Items.COPPER_INGOT)
                .define('E', ModItems.ELECTRITE_INGOT.get())
                .unlockedBy("has_electrite_ingot", has(ModItems.ELECTRITE_INGOT.get()))
                .save(consumer, key("cells/advanced_fluid_cell_housing"));

        // Item Storage Components
        cellComponent(consumer, "cells/cell_component_1m", ModItems.CELL_COMPONENT_1M.get(),
                AEItems.CELL_COMPONENT_256K, ModItems.QUANTUM_DUST.get(), ModItems.EMPIRITIC_PROCESSOR.get());
        cellComponent(consumer, "cells/cell_component_4m", ModItems.CELL_COMPONENT_4M.get(),
                ModItems.CELL_COMPONENT_1M.get(), ModItems.QUANTUM_DUST.get(), ModItems.EMPIRITIC_PROCESSOR.get());
        cellComponent(consumer, "cells/cell_component_16m", ModItems.CELL_COMPONENT_16M.get(),
                ModItems.CELL_COMPONENT_4M.get(), ModItems.QUANTUM_ELECTRITE_ALLOY.get(), ModItems.EMPIRITIC_PROCESSOR.get());
        cellComponent(consumer, "cells/cell_component_64m", ModItems.CELL_COMPONENT_64M.get(),
                ModItems.CELL_COMPONENT_16M.get(), ModItems.QUANTUM_ELECTRITE_ALLOY.get(), ModItems.EMPIRITIC_PROCESSOR.get());
        cellComponent(consumer, "cells/cell_component_256m", ModItems.CELL_COMPONENT_256M.get(),
                ModItems.CELL_COMPONENT_64M.get(), ModItems.QUANTUM_ELECTRITE_ALLOY.get(), ModItems.CENTRAL_CORE.get());

        // Fluid Storage Components
        cellComponent(consumer, "cells/fluid_cell_component_1m", ModItems.FLUID_CELL_COMPONENT_1M.get(),
                AEItems.CELL_COMPONENT_256K, Items.LAPIS_LAZULI, ModItems.EMPIRITIC_PROCESSOR.get());
        cellComponent(consumer, "cells/fluid_cell_component_4m", ModItems.FLUID_CELL_COMPONENT_4M.get(),
                ModItems.FLUID_CELL_COMPONENT_1M.get(), ModItems.QUANTUM_DUST.get(), ModItems.EMPIRITIC_PROCESSOR.get());
        cellComponent(consumer, "cells/fluid_cell_component_16m", ModItems.FLUID_CELL_COMPONENT_16M.get(),
                ModItems.FLUID_CELL_COMPONENT_4M.get(), ModItems.QUANTUM_ELECTRITE_ALLOY.get(), ModItems.EMPIRITIC_PROCESSOR.get());
        cellComponent(consumer, "cells/fluid_cell_component_64m", ModItems.FLUID_CELL_COMPONENT_64M.get(),
                ModItems.FLUID_CELL_COMPONENT_16M.get(), ModItems.QUANTUM_ELECTRITE_ALLOY.get(), ModItems.EMPIRITIC_PROCESSOR.get());
        cellComponent(consumer, "cells/fluid_cell_component_256m", ModItems.FLUID_CELL_COMPONENT_256M.get(),
                ModItems.FLUID_CELL_COMPONENT_64M.get(), ModItems.QUANTUM_ELECTRITE_ALLOY.get(), ModItems.CENTRAL_CORE.get());

        // Storage Cells (Housing + Component)
        storageCell(consumer, "cells/item_storage_cell_1m", ModItems.ITEM_STORAGE_CELL_1M.get(), ModItems.ADVANCED_ITEM_CELL_HOUSING.get(), ModItems.CELL_COMPONENT_1M.get());
        storageCell(consumer, "cells/item_storage_cell_4m", ModItems.ITEM_STORAGE_CELL_4M.get(), ModItems.ADVANCED_ITEM_CELL_HOUSING.get(), ModItems.CELL_COMPONENT_4M.get());
        storageCell(consumer, "cells/item_storage_cell_16m", ModItems.ITEM_STORAGE_CELL_16M.get(), ModItems.ADVANCED_ITEM_CELL_HOUSING.get(), ModItems.CELL_COMPONENT_16M.get());
        storageCell(consumer, "cells/item_storage_cell_64m", ModItems.ITEM_STORAGE_CELL_64M.get(), ModItems.ADVANCED_ITEM_CELL_HOUSING.get(), ModItems.CELL_COMPONENT_64M.get());
        storageCell(consumer, "cells/item_storage_cell_256m", ModItems.ITEM_STORAGE_CELL_256M.get(), ModItems.ADVANCED_ITEM_CELL_HOUSING.get(), ModItems.CELL_COMPONENT_256M.get());

        storageCell(consumer, "cells/fluid_storage_cell_1m", ModItems.FLUID_STORAGE_CELL_1M.get(), ModItems.ADVANCED_FLUID_CELL_HOUSING.get(), ModItems.FLUID_CELL_COMPONENT_1M.get());
        storageCell(consumer, "cells/fluid_storage_cell_4m", ModItems.FLUID_STORAGE_CELL_4M.get(), ModItems.ADVANCED_FLUID_CELL_HOUSING.get(), ModItems.FLUID_CELL_COMPONENT_4M.get());
        storageCell(consumer, "cells/fluid_storage_cell_16m", ModItems.FLUID_STORAGE_CELL_16M.get(), ModItems.ADVANCED_FLUID_CELL_HOUSING.get(), ModItems.FLUID_CELL_COMPONENT_16M.get());
        storageCell(consumer, "cells/fluid_storage_cell_64m", ModItems.FLUID_STORAGE_CELL_64M.get(), ModItems.ADVANCED_FLUID_CELL_HOUSING.get(), ModItems.FLUID_CELL_COMPONENT_64M.get());
        storageCell(consumer, "cells/fluid_storage_cell_256m", ModItems.FLUID_STORAGE_CELL_256M.get(), ModItems.ADVANCED_FLUID_CELL_HOUSING.get(), ModItems.FLUID_CELL_COMPONENT_256M.get());
    }

    private void buildCraftingUnitRecipes(RecipeOutput consumer) {
        shaped(RecipeCategory.MISC, ModBlocks.ADVANCED_CRAFTING_UNIT.get())
                .pattern("EPE")
                .pattern("CUC")
                .pattern("EPE")
                .define('E', ModItems.ELECTRITE_INGOT.get())
                .define('P', ModItems.EMPIRITIC_PROCESSOR.get())
                .define('C', AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT))
                .define('U', AEBlocks.CRAFTING_UNIT)
                .unlockedBy("has_empiritic_processor", has(ModItems.EMPIRITIC_PROCESSOR.get()))
                .save(consumer, key("crafting/advanced_crafting_unit"));

        shapeless(RecipeCategory.MISC, ModBlocks.ADVANCED_CRAFTING_MONITOR.get())
                .requires(ModBlocks.ADVANCED_CRAFTING_UNIT.get())
                .requires(AEParts.STORAGE_MONITOR)
                .unlockedBy("has_advanced_crafting_unit", has(ModBlocks.ADVANCED_CRAFTING_UNIT.get()))
                .save(consumer, key("crafting/advanced_crafting_monitor"));

        // Crafting Storages 1M..256M
        craftingStorage(consumer, "crafting/crafting_storage_1m", ModBlocks.CRAFTING_STORAGE_1M.get(), ModItems.CELL_COMPONENT_1M.get());
        craftingStorage(consumer, "crafting/crafting_storage_4m", ModBlocks.CRAFTING_STORAGE_4M.get(), ModItems.CELL_COMPONENT_4M.get());
        craftingStorage(consumer, "crafting/crafting_storage_16m", ModBlocks.CRAFTING_STORAGE_16M.get(), ModItems.CELL_COMPONENT_16M.get());
        craftingStorage(consumer, "crafting/crafting_storage_64m", ModBlocks.CRAFTING_STORAGE_64M.get(), ModItems.CELL_COMPONENT_64M.get());
        craftingStorage(consumer, "crafting/crafting_storage_256m", ModBlocks.CRAFTING_STORAGE_256M.get(), ModItems.CELL_COMPONENT_256M.get());

        // Crafting Accelerators 9x / 81x / 729x
        shaped(RecipeCategory.MISC, ModBlocks.CRAFTING_ACCELERATOR_9X.get())
                .pattern("APA")
                .pattern("AUA")
                .pattern(" P ")
                .define('A', AEBlocks.CRAFTING_ACCELERATOR)
                .define('P', ModItems.EMPIRITIC_PROCESSOR.get())
                .define('U', ModBlocks.ADVANCED_CRAFTING_UNIT.get())
                .unlockedBy("has_advanced_crafting_unit", has(ModBlocks.ADVANCED_CRAFTING_UNIT.get()))
                .save(consumer, key("crafting/crafting_accelerator_9x"));

        shaped(RecipeCategory.MISC, ModBlocks.CRAFTING_ACCELERATOR_81X.get())
                .pattern("ALA")
                .pattern("AUA")
                .pattern(" L ")
                .define('A', ModBlocks.CRAFTING_ACCELERATOR_9X.get())
                .define('L', ModItems.QUANTUM_ELECTRITE_ALLOY.get())
                .define('U', ModBlocks.ADVANCED_CRAFTING_UNIT.get())
                .unlockedBy("has_accelerator_9x", has(ModBlocks.CRAFTING_ACCELERATOR_9X.get()))
                .save(consumer, key("crafting/crafting_accelerator_81x"));

        shaped(RecipeCategory.MISC, ModBlocks.CRAFTING_ACCELERATOR_729X.get())
                .pattern("ACA")
                .pattern("AUA")
                .pattern(" L ")
                .define('A', ModBlocks.CRAFTING_ACCELERATOR_81X.get())
                .define('C', ModItems.CENTRAL_CORE.get())
                .define('L', ModItems.QUANTUM_ELECTRITE_ALLOY.get())
                .define('U', ModBlocks.ADVANCED_CRAFTING_UNIT.get())
                .unlockedBy("has_accelerator_81x", has(ModBlocks.CRAFTING_ACCELERATOR_81X.get()))
                .save(consumer, key("crafting/crafting_accelerator_729x"));
    }

    private void buildMachineRecipes(RecipeOutput consumer) {
        // Advanced Pattern Provider (block + part conversion)
        shaped(RecipeCategory.MISC, ModBlocks.ADVANCED_PATTERN_PROVIDER.get())
                .pattern("EPE")
                .pattern("FMA")
                .pattern("EPE")
                .define('E', ModItems.ELECTRITE_INGOT.get())
                .define('P', ModItems.EMPIRITIC_PROCESSOR.get())
                .define('F', AEItems.FORMATION_CORE)
                .define('M', AEBlocks.PATTERN_PROVIDER)
                .define('A', AEItems.ANNIHILATION_CORE)
                .unlockedBy("has_empiritic_processor", has(ModItems.EMPIRITIC_PROCESSOR.get()))
                .save(consumer, key("machines/advanced_pattern_provider"));

        shapeless(RecipeCategory.MISC, ModItems.ADVANCED_PATTERN_PROVIDER.get())
                .requires(ModBlocks.ADVANCED_PATTERN_PROVIDER.get())
                .unlockedBy("has_advanced_pattern_provider", has(ModBlocks.ADVANCED_PATTERN_PROVIDER.get()))
                .save(consumer, key("machines/advanced_pattern_provider_to_part"));

        shapeless(RecipeCategory.MISC, ModBlocks.ADVANCED_PATTERN_PROVIDER.get())
                .requires(ModItems.ADVANCED_PATTERN_PROVIDER.get())
                .unlockedBy("has_advanced_pattern_provider_part", has(ModItems.ADVANCED_PATTERN_PROVIDER.get()))
                .save(consumer, key("machines/advanced_pattern_provider_to_block"));

        // Extreme Pattern Encoding Terminal
        shaped(RecipeCategory.MISC, ModItems.EXTREME_PATTERN_TERMINAL.get())
                .pattern("APA")
                .pattern("CTC")
                .pattern("APA")
                .define('A', ModItems.QUANTUM_ELECTRITE_ALLOY.get())
                .define('P', ModItems.EMPIRITIC_PROCESSOR.get())
                .define('C', ModItems.CENTRAL_CORE.get())
                .define('T', AEParts.PATTERN_ENCODING_TERMINAL)
                .unlockedBy("has_central_core", has(ModItems.CENTRAL_CORE.get()))
                .save(consumer, key("machines/extreme_pattern_terminal"));

        // Extreme Molecular Assembler
        shaped(RecipeCategory.MISC, ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get())
                .pattern("MAM")
                .pattern("ACA")
                .pattern("MAM")
                .define('M', AEBlocks.MOLECULAR_ASSEMBLER)
                .define('A', ModItems.QUANTUM_ELECTRITE_ALLOY.get())
                .define('C', ModItems.CENTRAL_CORE.get())
                .unlockedBy("has_central_core", has(ModItems.CENTRAL_CORE.get()))
                .save(consumer, key("machines/extreme_molecular_assembler"));
    }

    private void cellComponent(
            RecipeOutput consumer,
            String path,
            ItemLike result,
            ItemLike previousTier,
            ItemLike dustOrAlloy,
            ItemLike processorOrCore
    ) {
        shaped(RecipeCategory.MISC, result)
                .pattern("DPD")
                .pattern("TGT")
                .pattern("DTD")
                .define('D', dustOrAlloy)
                .define('P', processorOrCore)
                .define('T', previousTier)
                .define('G', AEBlocks.QUARTZ_GLASS)
                .unlockedBy("has_prev_component", has(previousTier))
                .save(consumer, key(path));
    }

    private void storageCell(
            RecipeOutput consumer,
            String path,
            ItemLike cell,
            ItemLike housing,
            ItemLike component
    ) {
        shapeless(RecipeCategory.MISC, cell)
                .requires(housing)
                .requires(component)
                .unlockedBy("has_component", has(component))
                .save(consumer, key(path));
    }

    private void craftingStorage(
            RecipeOutput consumer,
            String path,
            ItemLike result,
            ItemLike component
    ) {
        shapeless(RecipeCategory.MISC, result)
                .requires(ModBlocks.ADVANCED_CRAFTING_UNIT.get())
                .requires(component)
                .unlockedBy("has_component", has(component))
                .save(consumer, key(path));
    }

    private static ResourceKey<Recipe<?>> key(String path) {
        return ResourceKey.create(Registries.RECIPE, id(path));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(AED.MOD_ID, path);
    }
}
