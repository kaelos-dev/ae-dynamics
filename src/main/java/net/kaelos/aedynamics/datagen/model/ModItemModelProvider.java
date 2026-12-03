package net.kaelos.aedynamics.datagen.model;

import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Objects;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, AED.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        pathItem(ModItems.ADVANCED_ITEM_CELL_HOUSING.get(), "cell");
        pathItem(ModItems.ADVANCED_FLUID_CELL_HOUSING.get(), "cell");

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

        pathItem(ModItems.FLUID_STORAGE_CELL_1024K.get(), "cell");
        pathItem(ModItems.FLUID_STORAGE_CELL_4096K.get(), "cell");
        pathItem(ModItems.FLUID_STORAGE_CELL_16384K.get(), "cell");
        pathItem(ModItems.FLUID_STORAGE_CELL_65536K.get(), "cell");
        pathItem(ModItems.FLUID_STORAGE_CELL_262144K.get(), "cell");

        pathItem(ModItems.MOLECULAR_STACK_CARD.get(), "upgrade");
        pathItem(ModItems.QUANTUM_SPEED_CARD.get(), "upgrade");
        pathItem(ModItems.EXPANSION_CARD.get(), "upgrade");

        withExistingParent(
                Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(ModItems.ADVANCED_PATTERN_PROVIDER.get())).getPath(),
                ResourceLocation.fromNamespaceAndPath("ae2", "item/cable_interface")
        )
                .texture("sides", modLoc("part/advanced_pattern_provider_sides"))
                .texture("back", modLoc("part/advanced_pattern_provider_back"))
                .texture("front", modLoc("part/advanced_pattern_provider"));

        pathItem(ModItems.EXTREME_PATTERN.get(), "pattern");

        withExistingParent(
                Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(ModItems.EXTREME_PATTERN_TERMINAL.get())).getPath(),
                ResourceLocation.fromNamespaceAndPath("ae2", "item/pattern_encoding_terminal")
        );
    }

    private void pathItem(Item item, String path) {
        String name = Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(item)).getPath();
        ResourceLocation texture = modLoc("item/" + path + "/" + name);
        if (!existingFileHelper.exists(texture, PackType.CLIENT_RESOURCES, ".png", "textures")) {
            existingFileHelper.trackGenerated(texture, PackType.CLIENT_RESOURCES, ".png", "textures");
        }
        withExistingParent(name, "item/generated")
                .texture("layer0", texture);
    }
}
