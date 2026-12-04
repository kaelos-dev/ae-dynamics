package net.kaelos.aedynamics.definitions;

import appeng.api.parts.IPart;
import appeng.api.parts.IPartItem;
import appeng.api.parts.PartModels;
import appeng.api.stacks.AEKeyType;
import appeng.block.crafting.CraftingUnitBlock;
import appeng.items.materials.StorageComponentItem;
import appeng.items.parts.PartItem;
import appeng.items.parts.PartModelsHelper;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.block.crafting.AdvancedCraftingUnitType;
import net.kaelos.aedynamics.item.DynamicUpgradeCardItem;
import net.kaelos.aedynamics.item.storage.TieredStorageCell;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Function;

public final class RegisterHelper {
    private RegisterHelper() {}

    public static RegistryObject<StorageComponentItem> registerComponent(String name, int kb) {
        return ModItems.registerItem(name, properties -> new StorageComponentItem(properties, kb), ModItems.ItemGroup.COMPONENT);
    }

    public static RegistryObject<TieredStorageCell> registerCell(
            String name, RegistryObject<StorageComponentItem> component, RegistryObject<Item> housing,
            double idleDrain, int kb, int bytesPerType, int totalTypes, AEKeyType keyType
    ) {
        return ModItems.registerItem(name, properties -> new TieredStorageCell(
                properties, component.get(), housing.get(), idleDrain, kb, bytesPerType, totalTypes, keyType
        ), ModItems.ItemGroup.CELL);
    }

    public static RegistryObject<Item> registerCard(String name) {
        String tooltipKey = "tooltip." + AED.MOD_ID + "." + name;
        return ModItems.registerItem(name, properties -> new DynamicUpgradeCardItem(properties, tooltipKey), ModItems.ItemGroup.CARD);
    }

    public static <T extends IPart> RegistryObject<PartItem<T>> registerPart(String name, Class<T> partClass, Function<IPartItem<T>, T> factory) {
        return ModItems.registerItem(name, properties -> {
            PartModels.registerModels(PartModelsHelper.createModels(partClass));
            return new PartItem<>(properties, partClass, factory);
        });
    }

    public static <T extends IPart> RegistryObject<PartItem<T>> registerPart(String name, Class<T> partClass, Function<IPartItem<T>, T> factory, ModItems.ItemGroup group) {
        return ModItems.registerItem(name, properties -> {
            PartModels.registerModels(PartModelsHelper.createModels(partClass));
            return new PartItem<>(properties, partClass, factory);
        }, group);
    }

    public static RegistryObject<CraftingUnitBlock> registerCraftingUnit(String name, AdvancedCraftingUnitType type) {
        return ModBlocks.registerBlock(name, () -> new CraftingUnitBlock(type));
    }
}
