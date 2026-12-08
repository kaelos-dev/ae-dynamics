package net.kaelos.aedynamics.definitions;

import appeng.api.parts.IPart;
import appeng.api.parts.IPartItem;
import appeng.api.parts.PartModels;
import appeng.api.stacks.AEKeyType;
import appeng.items.materials.StorageComponentItem;
import appeng.items.parts.PartItem;
import appeng.items.parts.PartModelsHelper;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.entity.part.provider.AdvancedPatternProviderPart;
import net.kaelos.aedynamics.entity.part.terminal.ExtremePatternTerminalPart;
import net.kaelos.aedynamics.item.card.DynamicUpgradeCardItem;
import net.kaelos.aedynamics.item.pattern.ExtremePatternItem;
import net.kaelos.aedynamics.item.storage.TieredStorageCell;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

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

    public static DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(AED.MOD_ID);

    private static final Map<ItemGroup, List<DeferredItem<? extends Item>>> GROUPS = new EnumMap<>(ItemGroup.class);

    // ==================== Cell Housing ====================
    public static final DeferredItem<Item> ADVANCED_ITEM_CELL_HOUSING = registerItem("advanced_item_cell_housing", Item::new, ItemGroup.CELL);
    public static final DeferredItem<Item> ADVANCED_FLUID_CELL_HOUSING = registerItem("advanced_fluid_cell_housing", Item::new, ItemGroup.CELL);

    // ==================== Components ====================
    public static final DeferredItem<StorageComponentItem> CELL_COMPONENT_1M = registerComponent("cell_component_1m", 1024);
    public static final DeferredItem<StorageComponentItem> CELL_COMPONENT_4M = registerComponent("cell_component_4m", 4096);
    public static final DeferredItem<StorageComponentItem> CELL_COMPONENT_16M = registerComponent("cell_component_16m", 16384);
    public static final DeferredItem<StorageComponentItem> CELL_COMPONENT_64M = registerComponent("cell_component_64m", 65536);
    public static final DeferredItem<StorageComponentItem> CELL_COMPONENT_256M = registerComponent("cell_component_256m", 262144);

    public static final DeferredItem<StorageComponentItem> FLUID_CELL_COMPONENT_1M = registerComponent("fluid_cell_component_1m", 1024);
    public static final DeferredItem<StorageComponentItem> FLUID_CELL_COMPONENT_4M = registerComponent("fluid_cell_component_4m", 4096);
    public static final DeferredItem<StorageComponentItem> FLUID_CELL_COMPONENT_16M = registerComponent("fluid_cell_component_16m", 16384);
    public static final DeferredItem<StorageComponentItem> FLUID_CELL_COMPONENT_64M = registerComponent("fluid_cell_component_64m", 65536);
    public static final DeferredItem<StorageComponentItem> FLUID_CELL_COMPONENT_256M = registerComponent("fluid_cell_component_256m", 262144);

    // ==================== Storage Cells ====================
    public static final DeferredItem<TieredStorageCell> ITEM_STORAGE_CELL_1M = registerCell("item_storage_cell_1m",
            CELL_COMPONENT_1M, ADVANCED_ITEM_CELL_HOUSING, 3.0, 1024, 4096, 128, AEKeyType.items());
    public static final DeferredItem<TieredStorageCell> ITEM_STORAGE_CELL_4M = registerCell("item_storage_cell_4m",
            CELL_COMPONENT_4M, ADVANCED_ITEM_CELL_HOUSING, 3.5, 4096, 8192, 256, AEKeyType.items());
    public static final DeferredItem<TieredStorageCell> ITEM_STORAGE_CELL_16M = registerCell("item_storage_cell_16m",
            CELL_COMPONENT_16M, ADVANCED_ITEM_CELL_HOUSING, 4.0, 16384, 16384, 512, AEKeyType.items());
    public static final DeferredItem<TieredStorageCell> ITEM_STORAGE_CELL_64M = registerCell("item_storage_cell_64m",
            CELL_COMPONENT_64M, ADVANCED_ITEM_CELL_HOUSING, 4.5, 65536, 32768, 1024, AEKeyType.items());
    public static final DeferredItem<TieredStorageCell> ITEM_STORAGE_CELL_256M = registerCell("item_storage_cell_256m",
            CELL_COMPONENT_256M, ADVANCED_ITEM_CELL_HOUSING, 5.0, 262144, 4096, Integer.MAX_VALUE, AEKeyType.items());

    public static final DeferredItem<TieredStorageCell> FLUID_STORAGE_CELL_1M = registerCell("fluid_storage_cell_1m",
            FLUID_CELL_COMPONENT_1M, ADVANCED_FLUID_CELL_HOUSING, 3.0, 1024, 8192, 16, AEKeyType.fluids());
    public static final DeferredItem<TieredStorageCell> FLUID_STORAGE_CELL_4M = registerCell("fluid_storage_cell_4m",
            FLUID_CELL_COMPONENT_4M, ADVANCED_FLUID_CELL_HOUSING, 3.5, 4096, 16384, 32, AEKeyType.fluids());
    public static final DeferredItem<TieredStorageCell> FLUID_STORAGE_CELL_16M = registerCell("fluid_storage_cell_16m",
            FLUID_CELL_COMPONENT_16M, ADVANCED_FLUID_CELL_HOUSING, 4.0, 16384, 32768, 64, AEKeyType.fluids());
    public static final DeferredItem<TieredStorageCell> FLUID_STORAGE_CELL_64M = registerCell("fluid_storage_cell_64m",
            FLUID_CELL_COMPONENT_64M, ADVANCED_FLUID_CELL_HOUSING, 4.5, 65536, 65536, 128, AEKeyType.fluids());
    public static final DeferredItem<TieredStorageCell> FLUID_STORAGE_CELL_256M = registerCell("fluid_storage_cell_256m",
            FLUID_CELL_COMPONENT_256M, ADVANCED_FLUID_CELL_HOUSING, 5.0, 262144, 4096, Integer.MAX_VALUE, AEKeyType.fluids());

    // ==================== Cards ====================
    public static final DeferredItem<Item> EMPIRITIC_CARD = registerItem("empiritic_card", Item::new, ItemGroup.CARD);
    public static final DeferredItem<Item> MOLECULAR_STACK_CARD = registerCard("molecular_stack_card");
    public static final DeferredItem<Item> QUANTUM_SPEED_CARD = registerCard("quantum_speed_card");
    public static final DeferredItem<Item> EXPANSION_CARD = registerCard("expansion_card");

    // ==================== Pattern Provider ====================
    public static final DeferredItem<PartItem<AdvancedPatternProviderPart>> ADVANCED_PATTERN_PROVIDER = registerPart(
            "advanced_pattern_provider_part", AdvancedPatternProviderPart.class, AdvancedPatternProviderPart::new);

    // ==================== Extreme ====================
    public static final DeferredItem<ExtremePatternItem> EXTREME_PATTERN =
            registerItem("extreme_pattern", ExtremePatternItem::new, ItemGroup.EXTREME);

    public static final DeferredItem<PartItem<ExtremePatternTerminalPart>> EXTREME_PATTERN_TERMINAL = registerPart(
            "extreme_pattern_terminal", ExtremePatternTerminalPart.class, ExtremePatternTerminalPart::new, ItemGroup.EXTREME);

    // ==================== Resources ====================
    public static final DeferredItem<Item> ELECTRITE_DUST = registerItem("electrite_dust", Item::new, ItemGroup.RESOURCES);
    public static final DeferredItem<Item> ELECTRITE_INGOT = registerItem("electrite_ingot", Item::new, ItemGroup.RESOURCES);
    public static final DeferredItem<Item> QUANTUM_DUST = registerItem("quantum_dust", Item::new, ItemGroup.RESOURCES);
    public static final DeferredItem<Item> QUANTUM_ELECTRITE_ALLOY = registerItem("quantum_electrite_alloy", Item::new, ItemGroup.RESOURCES);
    public static final DeferredItem<Item> EMPIRITIC_CRYSTAL = registerItem("empiritic_crystal", Item::new, ItemGroup.RESOURCES);
    public static final DeferredItem<Item> PRINTED_EMPIRITIC_CIRCUIT = registerItem("printed_empiritic_circuit", Item::new, ItemGroup.RESOURCES);
    public static final DeferredItem<Item> EMPIRITIC_PROCESSOR = registerItem("empiritic_processor", Item::new, ItemGroup.RESOURCES);
    public static final DeferredItem<Item> CENTRAL_CORE = registerItem("central_core", Item::new, ItemGroup.RESOURCES);

    // ==================== Hooks ====================
    private static DeferredItem<StorageComponentItem> registerComponent(String name, int kb) {
        return registerItem(name, prop -> new StorageComponentItem(prop, kb), ItemGroup.COMPONENT);
    }

    private static DeferredItem<TieredStorageCell> registerCell(
            String name, DeferredItem<StorageComponentItem> component, DeferredItem<Item> housing,
            double idleDrain, int kb, int bytesPerType, int totalTypes, AEKeyType keyType
    ) {
        return registerItem(name, prop -> new TieredStorageCell(
                prop, component.get(), housing.get(), idleDrain, kb, bytesPerType, totalTypes, keyType
        ), ItemGroup.CELL);
    }

    private static DeferredItem<Item> registerCard(String name) {
        String tooltipKey = "tooltip." + AED.MOD_ID + "." + name;
        return registerItem(name, prop -> new DynamicUpgradeCardItem(prop, tooltipKey), ItemGroup.CARD);
    }

    private static <T extends IPart> DeferredItem<PartItem<T>> registerPart(
            String name, Class<T> partClass, Function<IPartItem<T>, T> factory
    ) {
        return registerItem(name, properties -> {
            PartModels.registerModels(PartModelsHelper.createModels(partClass));
            return new PartItem<>(properties, partClass, factory);
        });
    }

    private static <T extends IPart> DeferredItem<PartItem<T>> registerPart(
            String name, Class<T> partClass, Function<IPartItem<T>, T> factory, ItemGroup group
    ) {
        return registerItem(name, properties -> {
            PartModels.registerModels(PartModelsHelper.createModels(partClass));
            return new PartItem<>(properties, partClass, factory);
        }, group);
    }

    // ==================== Register ====================
    public static List<Item> getGroup(ItemGroup group) {
        return GROUPS.getOrDefault(group, List.of()).stream()
                .<Item>map(DeferredItem::get)
                .toList();
    }

    private static <T extends Item> DeferredItem<T> registerItem(String name, Function<Item.Properties, T> item) {
        return ITEMS.register(name, () -> item.apply(new Item.Properties()));
    }

    private static <T extends Item> DeferredItem<T> registerItem(String name, Function<Item.Properties, T> item, ItemGroup group) {
        DeferredItem<T> object = registerItem(name, item);
        GROUPS.computeIfAbsent(group, k -> new ArrayList<>()).add(object);
        return object;
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    private ModItems() {}
}
