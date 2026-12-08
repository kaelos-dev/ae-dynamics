package net.kaelos.aedynamics.datagen.model;

import net.kaelos.aedynamics.AED;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.ModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

public class ModPartModelProvider extends ModelProvider<BlockModelBuilder> {
    private static final Direction[] STATUS_INDICATOR_FACES = {
            Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST
    };

    public ModPartModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, AED.MOD_ID, "part", BlockModelBuilder::new, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        advancedPatternProviderBase();
        statusIndicator("advanced_pattern_provider_off",
                modLoc("part/monitor_sides_status_off"), -1, false);
        statusIndicator("advanced_pattern_provider_on",
                modLoc("part/monitor_sides_status_on"), 3, true);
        statusIndicator("advanced_pattern_provider_has_channel",
                ResourceLocation.fromNamespaceAndPath("ae2", "part/monitor_sides_status_has_channel"), 1, true);

        extremePatternTerminal();
    }

    private void extremePatternTerminal() {
        ResourceLocation sides = modLoc("part/monitor_sides");
        ResourceLocation sidesStatus = modLoc("part/monitor_sides_status");
        ResourceLocation back = modLoc("part/monitor_back");
        ResourceLocation front = modLoc("part/monitor_front");
        ResourceLocation bright = modLoc("part/extreme_pattern_encoding_terminal_bright");
        ResourceLocation medium = modLoc("part/extreme_pattern_encoding_terminal_medium");
        ResourceLocation dark = modLoc("part/extreme_pattern_encoding_terminal_dark");
        trackTextures(sides, sidesStatus, back, front, bright, medium, dark);

        getBuilder("extreme_pattern_terminal_base")
                .parent(new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("ae2", "part/display_base")))
                .texture("sides", sides)
                .texture("sidesStatus", sidesStatus)
                .texture("back", back)
                .texture("front", front)
                .texture("particle", back);

        getBuilder("extreme_pattern_terminal_off")
                .parent(new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("ae2", "part/display_off")))
                .texture("lightsBright", bright)
                .texture("lightsMedium", medium)
                .texture("lightsDark", dark);

        getBuilder("extreme_pattern_terminal_on")
                .texture("lightsBright", bright)
                .texture("lightsMedium", medium)
                .texture("lightsDark", dark)
                .element()
                    .from(2, 2, 0).to(14, 14, 2)
                    .face(Direction.NORTH).texture("#lightsBright").tintindex(3).emissivity(15, 15).end()
                .end()
                .element()
                    .from(2, 2, 0).to(14, 14, 2)
                    .face(Direction.NORTH).texture("#lightsMedium").tintindex(2).emissivity(15, 15).end()
                .end()
                .element()
                    .from(2, 2, 0).to(14, 14, 2)
                    .face(Direction.NORTH).texture("#lightsDark").tintindex(1).emissivity(15, 15).end()
                .end();
    }

    private void advancedPatternProviderBase() {
        ResourceLocation sides = modLoc("part/advanced_pattern_provider_sides");
        ResourceLocation sidesStatus = modLoc("part/monitor_sides_status");
        ResourceLocation back = modLoc("part/advanced_pattern_provider_back");
        ResourceLocation front = modLoc("part/advanced_pattern_provider");
        trackTextures(sides, sidesStatus, back, front);

        getBuilder("advanced_pattern_provider_base")
                .texture("sides", sides)
                .texture("sidesStatus", sidesStatus)
                .texture("particle", back)
                .texture("back", back)
                .texture("front", front)
                .element()
                    .from(2, 2, 0).to(14, 14, 2)
                    .face(Direction.NORTH).uvs(2, 2, 14, 14).texture("#front").end()
                    .face(Direction.EAST).uvs(14, 2, 16, 14).texture("#sides").end()
                    .face(Direction.SOUTH).uvs(2, 2, 14, 14).texture("#back").end()
                    .face(Direction.WEST).uvs(0, 2, 2, 14).texture("#sides").end()
                    .face(Direction.UP).uvs(2, 0, 14, 2).texture("#sides").end()
                    .face(Direction.DOWN).uvs(2, 14, 14, 16).texture("#sides").end()
                .end()
                .element()
                    .from(5, 5, 3).to(11, 11, 4)
                    .face(Direction.NORTH).uvs(5, 5, 11, 11).texture("#front").end()
                    .face(Direction.EAST).uvs(12, 5, 13, 11).texture("#sides").end()
                    .face(Direction.SOUTH).uvs(5, 5, 11, 11).texture("#back").end()
                    .face(Direction.WEST).uvs(3, 5, 4, 11).texture("#sides").end()
                    .face(Direction.UP).uvs(5, 3, 11, 4).texture("#sides").end()
                    .face(Direction.DOWN).uvs(5, 12, 11, 13).texture("#sides").end()
                .end()
                .element()
                    .from(5, 5, 2).to(11, 11, 3)
                    .face(Direction.EAST).uvs(13, 5, 14, 11).texture("#sidesStatus").end()
                    .face(Direction.SOUTH).uvs(5, 5, 11, 11).texture("#back").end()
                    .face(Direction.WEST).uvs(2, 5, 3, 11).texture("#sidesStatus").end()
                    .face(Direction.UP).uvs(5, 2, 11, 3).texture("#sidesStatus").end()
                    .face(Direction.DOWN).uvs(5, 13, 11, 14).texture("#sidesStatus").end()
                .end();
    }

    private void statusIndicator(String name, ResourceLocation indicatorTexture, int tintIndex, boolean emissive) {
        trackTextures(indicatorTexture);
        var element = getBuilder(name)
                .texture("indicator", indicatorTexture)
                .element()
                .from(5, 5, 2).to(11, 11, 3);

        for (Direction face : STATUS_INDICATOR_FACES) {
            var faceBuilder = element.face(face).texture("#indicator");
            if (tintIndex >= 0) {
                faceBuilder.tintindex(tintIndex);
            }
            if (emissive) {
                faceBuilder.emissivity(15, 15);
            }
            faceBuilder.end();
        }

        element.end();
    }

    private void trackTextures(ResourceLocation... textures) {
        for (ResourceLocation texture : textures) {
            if (!existingFileHelper.exists(texture, PackType.CLIENT_RESOURCES, ".png", "textures")) {
                existingFileHelper.trackGenerated(texture, PackType.CLIENT_RESOURCES, ".png", "textures");
            }
        }
    }

    @Override
    public @NotNull String getName() {
        return "Part Models: " + modid;
    }
}
