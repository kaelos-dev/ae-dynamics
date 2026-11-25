package net.kaelos.aedynamics.datagen.model;

import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Objects;

public class AEDItemModelProvider extends ItemModelProvider {
    public AEDItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, AED.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        pathItem(ModItems.ADVANCED_ITEM_CELL_HOUSING.get(), "cell");

        pathItem(ModItems.CELL_COMPONENT_1024K.get(), "component");
        pathItem(ModItems.CELL_COMPONENT_4096K.get(), "component");
        pathItem(ModItems.CELL_COMPONENT_16384K.get(), "component");
        pathItem(ModItems.CELL_COMPONENT_65536K.get(), "component");
        pathItem(ModItems.CELL_COMPONENT_262144K.get(), "component");

        pathItem(ModItems.ITEM_STORAGE_CELL_1024K.get(), "cell");
        pathItem(ModItems.ITEM_STORAGE_CELL_4096K.get(), "cell");
        pathItem(ModItems.ITEM_STORAGE_CELL_16384K.get(), "cell");
        pathItem(ModItems.ITEM_STORAGE_CELL_65536K.get(), "cell");
        pathItem(ModItems.ITEM_STORAGE_CELL_262144K.get(), "cell");

        pathItem(ModItems.EMPIRITIC_CRYSTAL.get(), "crystal");
        pathItem(ModItems.EMPIRITIC_DUST.get(), "crystal");
        pathItem(ModItems.PRINTED_EMPIRITIC_PROCESSOR.get(), "processor");
        pathItem(ModItems.EMPIRITIC_PROCESSOR.get(), "processor");

        pathItem(ModItems.MOLECULAR_STACK_CARD.get(), "upgrade");
        pathItem(ModItems.ADVANCED_SPEED_CARD.get(), "upgrade");
        pathItem(ModItems.EXPANSION_CARD.get(), "upgrade");

        pathItem(ModItems.ELECTRITE_DUST.get(), "material");
        pathItem(ModItems.ELECTRITE_INGOT.get(), "material");

        withExistingParent(
                Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(ModItems.ADVANCED_PATTERN_PROVIDER.get())).getPath(),
                ResourceLocation.fromNamespaceAndPath("ae2", "item/cable_interface")
        )
                .texture("sides", modLoc("part/advanced_pattern_provider_sides"))
                .texture("back", modLoc("part/advanced_pattern_provider_back"))
                .texture("front", modLoc("part/advanced_pattern_provider"));
    }

    private void pathItem(Item item, String path) {
        String name = Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(item)).getPath();
        withExistingParent(name, "item/generated")
                .texture("layer0", modLoc("item/" + path + "/" + name));
    }
}
