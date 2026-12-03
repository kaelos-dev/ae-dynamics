package net.kaelos.aedynamics.definitions;

import appeng.block.crafting.CraftingMonitorBlock;
import appeng.block.crafting.CraftingUnitBlock;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.block.crafting.AdvancedCraftingUnitType;
import net.kaelos.aedynamics.block.crafting.AdvancedPatternProviderBlock;
import net.kaelos.aedynamics.block.crafting.ExtremeMolecularAssemblerBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, AED.MOD_ID);

    // ==================== Crafting ====================
    public static final RegistryObject<CraftingUnitBlock> ADVANCED_CRAFTING_UNIT =
            RegisterHelper.registerCraftingUnit("advanced_crafting_unit", AdvancedCraftingUnitType.UNIT);
    public static final RegistryObject<CraftingMonitorBlock> ADVANCED_CRAFTING_MONITOR =
            registerBlock("advanced_crafting_monitor", () -> new CraftingMonitorBlock(AdvancedCraftingUnitType.MONITOR));

    // ==================== Crafting Accelerators ====================
    public static final RegistryObject<CraftingUnitBlock> CRAFTING_ACCELERATOR_9X =
            RegisterHelper.registerCraftingUnit("crafting_accelerator_9x", AdvancedCraftingUnitType.ACCELERATOR_9X);
    public static final RegistryObject<CraftingUnitBlock> CRAFTING_ACCELERATOR_81X =
            RegisterHelper.registerCraftingUnit("crafting_accelerator_81x", AdvancedCraftingUnitType.ACCELERATOR_81X);
    public static final RegistryObject<CraftingUnitBlock> CRAFTING_ACCELERATOR_729X =
            RegisterHelper.registerCraftingUnit("crafting_accelerator_729x", AdvancedCraftingUnitType.ACCELERATOR_729X);

    // ==================== Crafting Storages ====================
    public static final RegistryObject<CraftingUnitBlock> CRAFTING_STORAGE_1M =
            RegisterHelper.registerCraftingUnit("crafting_storage_1m", AdvancedCraftingUnitType.STORAGE_1M);
    public static final RegistryObject<CraftingUnitBlock> CRAFTING_STORAGE_4M =
            RegisterHelper.registerCraftingUnit("crafting_storage_4m", AdvancedCraftingUnitType.STORAGE_4M);
    public static final RegistryObject<CraftingUnitBlock> CRAFTING_STORAGE_16M =
            RegisterHelper.registerCraftingUnit("crafting_storage_16m", AdvancedCraftingUnitType.STORAGE_16M);
    public static final RegistryObject<CraftingUnitBlock> CRAFTING_STORAGE_64M =
            RegisterHelper.registerCraftingUnit("crafting_storage_64m", AdvancedCraftingUnitType.STORAGE_64M);
    public static final RegistryObject<CraftingUnitBlock> CRAFTING_STORAGE_256M =
            RegisterHelper.registerCraftingUnit("crafting_storage_256m", AdvancedCraftingUnitType.STORAGE_256M);

    // ==================== Pattern Provider ====================
    public static final RegistryObject<AdvancedPatternProviderBlock> ADVANCED_PATTERN_PROVIDER =
            registerBlock("advanced_pattern_provider", AdvancedPatternProviderBlock::new);

    // ==================== Extreme ====================
    public static final RegistryObject<ExtremeMolecularAssemblerBlock> EXTREME_MOLECULAR_ASSEMBLER =
            registerBlock("extreme_molecular_assembler", ExtremeMolecularAssemblerBlock::new);

    // ==================== Register ====================
    public static List<Block> getBlocks(Class<? extends Block> type) {
        return BLOCKS.getEntries().stream()
                .map(RegistryObject::get)
                .filter(type::isInstance)
                .toList();
    }

    public static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, RegistryObject<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
