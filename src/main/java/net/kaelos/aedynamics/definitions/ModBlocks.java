package net.kaelos.aedynamics.definitions;

import appeng.block.crafting.CraftingUnitBlock;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.block.crafting.AdvancedCraftingUnitType;
import net.kaelos.aedynamics.block.crafting.AdvancedPatternProviderBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, AED.MOD_ID);

    public static final RegistryObject<CraftingUnitBlock> ADVANCED_CRAFTING_UNIT =
            registerCraftingUnit("advanced_crafting_unit", AdvancedCraftingUnitType.UNIT);

    public static final RegistryObject<CraftingUnitBlock> CRAFTING_STORAGE_1024K =
            registerCraftingUnit("crafting_storage_1024k", AdvancedCraftingUnitType.STORAGE_1024K);
    public static final RegistryObject<CraftingUnitBlock> CRAFTING_STORAGE_4096K =
            registerCraftingUnit("crafting_storage_4096k", AdvancedCraftingUnitType.STORAGE_4096K);
    public static final RegistryObject<CraftingUnitBlock> CRAFTING_STORAGE_16384K =
            registerCraftingUnit("crafting_storage_16384k", AdvancedCraftingUnitType.STORAGE_16384K);
    public static final RegistryObject<CraftingUnitBlock> CRAFTING_STORAGE_65536K =
            registerCraftingUnit("crafting_storage_65536k", AdvancedCraftingUnitType.STORAGE_65536K);
    public static final RegistryObject<CraftingUnitBlock> CRAFTING_STORAGE_262144K =
            registerCraftingUnit("crafting_storage_262144k", AdvancedCraftingUnitType.STORAGE_262144K);

    public static final RegistryObject<AdvancedPatternProviderBlock> ADVANCED_PATTERN_PROVIDER =
            registerBlock("advanced_pattern_provider", AdvancedPatternProviderBlock::new);

    private static RegistryObject<CraftingUnitBlock> registerCraftingUnit(String name, AdvancedCraftingUnitType type) {
        return registerBlock(name, () -> new CraftingUnitBlock(type));
    }

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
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
