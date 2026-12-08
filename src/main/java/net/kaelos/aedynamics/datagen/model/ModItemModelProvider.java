package net.kaelos.aedynamics.datagen.model;

import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.Objects;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, AED.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        registerGroup(ModItems.ItemGroup.RESOURCES, "resources");
        registerGroup(ModItems.ItemGroup.COMPONENT, "component");
        registerGroup(ModItems.ItemGroup.CELL, "cell");
        registerGroup(ModItems.ItemGroup.CARD, "card");

        pathItem(ModItems.EXTREME_PATTERN.get(), "pattern");

        ResourceLocation sidesTex = modLoc("part/advanced_pattern_provider_sides");
        ResourceLocation backTex = modLoc("part/advanced_pattern_provider_back");
        ResourceLocation frontTex = modLoc("part/advanced_pattern_provider");
        trackTextures(sidesTex, backTex, frontTex);

        getBuilder(itemName(ModItems.ADVANCED_PATTERN_PROVIDER.get()))
                .parent(new ModelFile.UncheckedModelFile(ae2Loc("item/cable_interface")))
                .texture("sides", sidesTex)
                .texture("back", backTex)
                .texture("front", frontTex);

        ResourceLocation termSides = modLoc("part/monitor_sides");
        ResourceLocation termBack = modLoc("part/monitor_back");
        ResourceLocation termFront = modLoc("part/monitor_front");
        ResourceLocation termBright = modLoc("part/extreme_pattern_encoding_terminal_bright");
        ResourceLocation termMedium = modLoc("part/extreme_pattern_encoding_terminal_medium");
        ResourceLocation termDark = modLoc("part/extreme_pattern_encoding_terminal_dark");
        trackTextures(termSides, termBack, termFront, termBright, termMedium, termDark);

        getBuilder(itemName(ModItems.EXTREME_PATTERN_TERMINAL.get()))
                .parent(new ModelFile.UncheckedModelFile(ae2Loc("item/display_base")))
                .texture("sides", termSides)
                .texture("back", termBack)
                .texture("front_base", termFront)
                .texture("front_bright", termBright)
                .texture("front_medium", termMedium)
                .texture("front_dark", termDark);
    }

    private void registerGroup(ModItems.ItemGroup group, String folder) {
        ModItems.getGroup(group).forEach(item -> pathItem(item, folder));
    }

    private void pathItem(Item item, String folder) {
        String name = itemName(item);
        ResourceLocation texture = modLoc("item/" + folder + "/" + name);
        trackTextures(texture);
        withExistingParent(name, "item/generated").texture("layer0", texture);
    }

    private void trackTextures(ResourceLocation... textures) {
        for (ResourceLocation texture : textures) {
            if (!existingFileHelper.exists(texture, PackType.CLIENT_RESOURCES, ".png", "textures")) {
                existingFileHelper.trackGenerated(texture, PackType.CLIENT_RESOURCES, ".png", "textures");
            }
        }
    }

    private static String itemName(Item item) {
        return Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)).getPath();
    }

    private static ResourceLocation ae2Loc(String path) {
        return ResourceLocation.fromNamespaceAndPath("ae2", path);
    }
}
