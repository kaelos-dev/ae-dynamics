package net.kaelos.aedynamics.definitions;

import appeng.api.stacks.AEKeyType;
import appeng.items.materials.StorageComponentItem;
import appeng.items.parts.PartItem;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.entity.part.AdvancedPatternProviderPart;
import net.kaelos.aedynamics.entity.part.ExtremePatternTerminalPart;
import net.kaelos.aedynamics.item.ExtremePatternItem;
import net.kaelos.aedynamics.item.storage.TieredStorageCell;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ModItems {
    public enum ItemGroup {
        COMPONENT,
        CELL,
        CARD,
        EXTREME,
        RESOURCES
    }

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AED.MOD_ID);

    private static final Map<ItemGroup, List<RegistryObject<? extends Item>>> GROUPS = new EnumMap<>(ItemGroup.class);

    // ==================== Cell Housing ====================
    public static final RegistryObject<Item> ADVANCED_ITEM_CELL_HOUSING = registerItem("advanced_item_cell_housing", Item::new, ItemGroup.CELL);
    public static final RegistryObject<Item> ADVANCED_FLUID_CELL_HOUSING = registerItem("advanced_fluid_cell_housing", Item::new, ItemGroup.CELL);

    // ==================== Components ====================
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_1M = RegisterHelper.registerComponent("cell_component_1m", 1024);
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_4M = RegisterHelper.registerComponent("cell_component_4m", 4096);
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_16M = RegisterHelper.registerComponent("cell_component_16m", 16384);
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_64M = RegisterHelper.registerComponent("cell_component_64m", 65536);
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_256M = RegisterHelper.registerComponent("cell_component_256m", 262144);

    public static final RegistryObject<StorageComponentItem> FLUID_CELL_COMPONENT_1M = RegisterHelper.registerComponent("fluid_cell_component_1m", 1024);
    public static final RegistryObject<StorageComponentItem> FLUID_CELL_COMPONENT_4M = RegisterHelper.registerComponent("fluid_cell_component_4m", 4096);
    public static final RegistryObject<StorageComponentItem> FLUID_CELL_COMPONENT_16M = RegisterHelper.registerComponent("fluid_cell_component_16m", 16384);
    public static final RegistryObject<StorageComponentItem> FLUID_CELL_COMPONENT_64M = RegisterHelper.registerComponent("fluid_cell_component_64m", 65536);
    public static final RegistryObject<StorageComponentItem> FLUID_CELL_COMPONENT_256M = RegisterHelper.registerComponent("fluid_cell_component_256m", 262144);

    // ==================== Storage Cells ====================
    public static final RegistryObject<TieredStorageCell> ITEM_STORAGE_CELL_1M =
            RegisterHelper.registerCell("item_storage_cell_1m", CELL_COMPONENT_1M, ADVANCED_ITEM_CELL_HOUSING, 3.0, 1024, 4096, 128, AEKeyType.items());
    public static final RegistryObject<TieredStorageCell> ITEM_STORAGE_CELL_4M =
            RegisterHelper.registerCell("item_storage_cell_4m", CELL_COMPONENT_4M, ADVANCED_ITEM_CELL_HOUSING, 3.5, 4096, 8192, 256, AEKeyType.items());
    public static final RegistryObject<TieredStorageCell> ITEM_STORAGE_CELL_16M =
            RegisterHelper.registerCell("item_storage_cell_16m", CELL_COMPONENT_16M, ADVANCED_ITEM_CELL_HOUSING, 4.0, 16384, 16384, 512, AEKeyType.items());
    public static final RegistryObject<TieredStorageCell> ITEM_STORAGE_CELL_64M =
            RegisterHelper.registerCell("item_storage_cell_64m", CELL_COMPONENT_64M, ADVANCED_ITEM_CELL_HOUSING, 4.5, 65536, 32768, 1024, AEKeyType.items());
    public static final RegistryObject<TieredStorageCell> ITEM_STORAGE_CELL_256M =
            RegisterHelper.registerCell("item_storage_cell_256m", CELL_COMPONENT_256M, ADVANCED_ITEM_CELL_HOUSING, 5.0, 262144, 4096, Integer.MAX_VALUE, AEKeyType.items());

    public static final RegistryObject<TieredStorageCell> FLUID_STORAGE_CELL_1M =
            RegisterHelper.registerCell("fluid_storage_cell_1m", FLUID_CELL_COMPONENT_1M, ADVANCED_FLUID_CELL_HOUSING, 3.0, 1024, 8192, 16, AEKeyType.fluids());
    public static final RegistryObject<TieredStorageCell> FLUID_STORAGE_CELL_4M =
            RegisterHelper.registerCell("fluid_storage_cell_4m", FLUID_CELL_COMPONENT_4M, ADVANCED_FLUID_CELL_HOUSING, 3.5, 4096, 16384, 32, AEKeyType.fluids());
    public static final RegistryObject<TieredStorageCell> FLUID_STORAGE_CELL_16M =
            RegisterHelper.registerCell("fluid_storage_cell_16m", FLUID_CELL_COMPONENT_16M, ADVANCED_FLUID_CELL_HOUSING, 4.0, 16384, 32768, 64, AEKeyType.fluids());
    public static final RegistryObject<TieredStorageCell> FLUID_STORAGE_CELL_64M =
            RegisterHelper.registerCell("fluid_storage_cell_64m", FLUID_CELL_COMPONENT_64M, ADVANCED_FLUID_CELL_HOUSING, 4.5, 65536, 65536, 128, AEKeyType.fluids());
    public static final RegistryObject<TieredStorageCell> FLUID_STORAGE_CELL_256M =
            RegisterHelper.registerCell("fluid_storage_cell_256m", FLUID_CELL_COMPONENT_256M, ADVANCED_FLUID_CELL_HOUSING, 5.0, 262144, 4096, Integer.MAX_VALUE, AEKeyType.fluids());

    // ==================== Cards ====================
    public static final RegistryObject<Item> EMPIRITIC_CARD = registerItem("empiritic_card", Item::new, ItemGroup.CARD);
    public static final RegistryObject<Item> MOLECULAR_STACK_CARD = RegisterHelper.registerCard("molecular_stack_card");
    public static final RegistryObject<Item> QUANTUM_SPEED_CARD = RegisterHelper.registerCard("quantum_speed_card");
    public static final RegistryObject<Item> EXPANSION_CARD = RegisterHelper.registerCard("expansion_card");

    // ==================== Pattern Provider ====================
    public static final RegistryObject<PartItem<AdvancedPatternProviderPart>> ADVANCED_PATTERN_PROVIDER = RegisterHelper.registerPart(
            "advanced_pattern_provider_part", AdvancedPatternProviderPart.class, AdvancedPatternProviderPart::new);

    // ==================== Extreme ====================
    public static final RegistryObject<ExtremePatternItem> EXTREME_PATTERN = registerItem("extreme_pattern", ExtremePatternItem::new, ItemGroup.EXTREME);

    public static final RegistryObject<PartItem<ExtremePatternTerminalPart>> EXTREME_PATTERN_TERMINAL = RegisterHelper.registerPart(
            "extreme_pattern_terminal", ExtremePatternTerminalPart.class, ExtremePatternTerminalPart::new, ItemGroup.EXTREME);

    // ==================== Resources ====================
    public static final RegistryObject<Item> ELECTRITE_DUST = registerItem("electrite_dust", Item::new, ItemGroup.RESOURCES);
    public static final RegistryObject<Item> ELECTRITE_INGOT = registerItem("electrite_ingot", Item::new, ItemGroup.RESOURCES);
    public static final RegistryObject<Item> QUANTUM_DUST = registerItem("quantum_dust", Item::new, ItemGroup.RESOURCES);
    public static final RegistryObject<Item> QUANTUM_ELECTRITE_ALLOY = registerItem("quantum_electrite_alloy", Item::new, ItemGroup.RESOURCES);
    public static final RegistryObject<Item> EMPIRITIC_CRYSTAL = registerItem("empiritic_crystal", Item::new, ItemGroup.RESOURCES);
    public static final RegistryObject<Item> PRINTED_EMPIRITIC_CIRCUIT = registerItem("printed_empiritic_circuit", Item::new, ItemGroup.RESOURCES);
    public static final RegistryObject<Item> EMPIRITIC_PROCESSOR = registerItem("empiritic_processor", Item::new, ItemGroup.RESOURCES);
    public static final RegistryObject<Item> CENTRAL_CORE = registerItem("central_core", Item::new, ItemGroup.RESOURCES);

    // ==================== Register ====================
    public static List<Item> getGroup(ItemGroup group) {
        return GROUPS.getOrDefault(group, List.of()).stream()
                .<Item>map(RegistryObject::get)
                .toList();
    }

    public static <T extends Item> RegistryObject<T> registerItem(String name, Function<Item.Properties, T> factory) {
        return ITEMS.register(name, () -> factory.apply(new Item.Properties()));
    }

    public static <T extends Item> RegistryObject<T> registerItem(String name, Function<Item.Properties, T> factory, ItemGroup group) {
        RegistryObject<T> item = registerItem(name, factory);
        GROUPS.computeIfAbsent(group, k -> new ArrayList<>()).add(item);
        return item;
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
