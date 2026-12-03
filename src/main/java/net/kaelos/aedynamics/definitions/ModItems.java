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
        EXTREME
    }

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AED.MOD_ID);

    private static final Map<ItemGroup, List<RegistryObject<? extends Item>>> GROUPS = new EnumMap<>(ItemGroup.class);

    // ==================== Cell Housing ====================
    public static final RegistryObject<Item> ADVANCED_ITEM_CELL_HOUSING = registerItem("advanced_item_cell_housing", Item::new, ItemGroup.CELL);
    public static final RegistryObject<Item> ADVANCED_FLUID_CELL_HOUSING = registerItem("advanced_fluid_cell_housing", Item::new, ItemGroup.CELL);

    // ==================== Components ====================
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_1024K = RegisterHelper.registerComponent("cell_component_1024k", 1024);
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_4096K = RegisterHelper.registerComponent("cell_component_4096k", 4096);
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_16384K = RegisterHelper.registerComponent("cell_component_16384k", 16384);
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_65536K = RegisterHelper.registerComponent("cell_component_65536k", 65536);
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_262144K = RegisterHelper.registerComponent("cell_component_262144k", 262144);

    // ==================== Storage Cells ====================
    public static final RegistryObject<TieredStorageCell> ITEM_STORAGE_CELL_1024K =
            RegisterHelper.registerCell("item_storage_cell_1024k", CELL_COMPONENT_1024K, ADVANCED_ITEM_CELL_HOUSING, 3.0, 1024, 4096, 128, AEKeyType.items());
    public static final RegistryObject<TieredStorageCell> ITEM_STORAGE_CELL_4096K =
            RegisterHelper.registerCell("item_storage_cell_4096k", CELL_COMPONENT_4096K, ADVANCED_ITEM_CELL_HOUSING, 3.5, 4096, 8192, 256, AEKeyType.items());
    public static final RegistryObject<TieredStorageCell> ITEM_STORAGE_CELL_16384K =
            RegisterHelper.registerCell("item_storage_cell_16384k", CELL_COMPONENT_16384K, ADVANCED_ITEM_CELL_HOUSING, 4.0, 16384, 16384, 512, AEKeyType.items());
    public static final RegistryObject<TieredStorageCell> ITEM_STORAGE_CELL_65536K =
            RegisterHelper.registerCell("item_storage_cell_65536k", CELL_COMPONENT_65536K, ADVANCED_ITEM_CELL_HOUSING, 4.5, 65536, 32768, 1024, AEKeyType.items());
    public static final RegistryObject<TieredStorageCell> ITEM_STORAGE_CELL_262144K =
            RegisterHelper.registerCell("item_storage_cell_262144k", CELL_COMPONENT_262144K, ADVANCED_ITEM_CELL_HOUSING, 5.0, 262144, 4096, Integer.MAX_VALUE, AEKeyType.items());

    public static final RegistryObject<TieredStorageCell> FLUID_STORAGE_CELL_1024K =
            RegisterHelper.registerCell("fluid_storage_cell_1024k", CELL_COMPONENT_1024K, ADVANCED_FLUID_CELL_HOUSING, 3.0, 1024, 8192, 16, AEKeyType.fluids());
    public static final RegistryObject<TieredStorageCell> FLUID_STORAGE_CELL_4096K =
            RegisterHelper.registerCell("fluid_storage_cell_4096k", CELL_COMPONENT_4096K, ADVANCED_FLUID_CELL_HOUSING, 3.5, 4096, 16384, 32, AEKeyType.fluids());
    public static final RegistryObject<TieredStorageCell> FLUID_STORAGE_CELL_16384K =
            RegisterHelper.registerCell("fluid_storage_cell_16384k", CELL_COMPONENT_16384K, ADVANCED_FLUID_CELL_HOUSING, 4.0, 16384, 32768, 64, AEKeyType.fluids());
    public static final RegistryObject<TieredStorageCell> FLUID_STORAGE_CELL_65536K =
            RegisterHelper.registerCell("fluid_storage_cell_65536k", CELL_COMPONENT_65536K, ADVANCED_FLUID_CELL_HOUSING, 4.5, 65536, 65536, 128, AEKeyType.fluids());
    public static final RegistryObject<TieredStorageCell> FLUID_STORAGE_CELL_262144K =
            RegisterHelper.registerCell("fluid_storage_cell_262144k", CELL_COMPONENT_262144K, ADVANCED_FLUID_CELL_HOUSING, 5.0, 262144, 4096, Integer.MAX_VALUE, AEKeyType.fluids());

    // ==================== Cards ====================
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
