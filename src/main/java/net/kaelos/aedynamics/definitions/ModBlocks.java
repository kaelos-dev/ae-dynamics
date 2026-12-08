package net.kaelos.aedynamics.definitions;

import appeng.block.crafting.CraftingMonitorBlock;
import appeng.block.crafting.CraftingUnitBlock;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.block.molecularassembler.ExtremeMolecularAssemblerBlock;
import net.kaelos.aedynamics.block.provider.AdvancedPatternProviderBlock;
import net.kaelos.aedynamics.block.unit.AdvancedCraftingUnitType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Function;

public class ModBlocks {
    public static DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(AED.MOD_ID);

    // ==================== Crafting ====================
    public static final DeferredBlock<CraftingUnitBlock> ADVANCED_CRAFTING_UNIT =
            registerCraftingUnit("advanced_crafting_unit", AdvancedCraftingUnitType.UNIT);
    public static final DeferredBlock<CraftingMonitorBlock> ADVANCED_CRAFTING_MONITOR =
            registerBlock("advanced_crafting_monitor", prop -> new CraftingMonitorBlock(AdvancedCraftingUnitType.MONITOR));

    // ==================== Crafting Accelerators ====================
    public static final DeferredBlock<CraftingUnitBlock> CRAFTING_ACCELERATOR_9X =
            registerCraftingUnit("crafting_accelerator_9x", AdvancedCraftingUnitType.ACCELERATOR_9X);
    public static final DeferredBlock<CraftingUnitBlock> CRAFTING_ACCELERATOR_81X =
            registerCraftingUnit("crafting_accelerator_81x", AdvancedCraftingUnitType.ACCELERATOR_81X);
    public static final DeferredBlock<CraftingUnitBlock> CRAFTING_ACCELERATOR_729X =
            registerCraftingUnit("crafting_accelerator_729x", AdvancedCraftingUnitType.ACCELERATOR_729X);

    // ==================== Crafting Storages ====================
    public static final DeferredBlock<CraftingUnitBlock> CRAFTING_STORAGE_1M =
            registerCraftingUnit("crafting_storage_1m", AdvancedCraftingUnitType.STORAGE_1M);
    public static final DeferredBlock<CraftingUnitBlock> CRAFTING_STORAGE_4M =
            registerCraftingUnit("crafting_storage_4m", AdvancedCraftingUnitType.STORAGE_4M);
    public static final DeferredBlock<CraftingUnitBlock> CRAFTING_STORAGE_16M =
            registerCraftingUnit("crafting_storage_16m", AdvancedCraftingUnitType.STORAGE_16M);
    public static final DeferredBlock<CraftingUnitBlock> CRAFTING_STORAGE_64M =
            registerCraftingUnit("crafting_storage_64m", AdvancedCraftingUnitType.STORAGE_64M);
    public static final DeferredBlock<CraftingUnitBlock> CRAFTING_STORAGE_256M =
            registerCraftingUnit("crafting_storage_256m", AdvancedCraftingUnitType.STORAGE_256M);

    // ==================== Pattern Provider ====================
    public static final DeferredBlock<AdvancedPatternProviderBlock> ADVANCED_PATTERN_PROVIDER =
            registerBlock("advanced_pattern_provider", prop -> new AdvancedPatternProviderBlock());

    // ==================== Extreme ====================
    public static final DeferredBlock<ExtremeMolecularAssemblerBlock> EXTREME_MOLECULAR_ASSEMBLER =
            registerBlock("extreme_molecular_assembler", prop -> new ExtremeMolecularAssemblerBlock());

    // ==================== Hooks ====================
    public static DeferredBlock<CraftingUnitBlock> registerCraftingUnit(String name, AdvancedCraftingUnitType type) {
        return registerBlock(name, prop -> new CraftingUnitBlock(type));
    }

    // ==================== Register ====================
    public static List<Block> getBlocks(Class<? extends Block> type) {
        return BLOCKS.getEntries().stream()
                .<Block>map(DeferredHolder::get)
                .filter(type::isInstance)
                .toList();
    }

    public static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> block) {
        DeferredBlock<T> object = BLOCKS.registerBlock(name, block);
        registerBlockItem(name, object);
        return object;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }

    private ModBlocks() {}
}
