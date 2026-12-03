package net.kaelos.aedynamics.datagen.model;

import appeng.block.crafting.CraftingUnitBlock;
import appeng.block.crafting.PushDirection;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.block.crafting.AdvancedCraftingUnitType;
import net.kaelos.aedynamics.block.crafting.AdvancedPatternProviderBlock;
import net.kaelos.aedynamics.block.crafting.ExtremeMolecularAssemblerBlock;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Objects;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, AED.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        for (AdvancedCraftingUnitType type : AdvancedCraftingUnitType.values()) {
            if (type == AdvancedCraftingUnitType.MONITOR) {
                craftingMonitor(type.getBlock());
            } else {
                craftingUnit(type.getBlock());
            }
        }

        patternProviderBlock();
        extremeMolecularAssembler();
    }

    private void craftingUnit(Block block) {
        String name = blockName(block);
        ResourceLocation texture = modLoc("block/crafting/" + name);
        trackTextures(texture);

        ModelFile unformed = models().cubeAll("block/crafting/" + name, texture);
        ModelFile formed = formedModel(name);

        getVariantBuilder(block)
                .partialState().with(CraftingUnitBlock.FORMED, false)
                .modelForState().modelFile(unformed).addModel()
                .partialState().with(CraftingUnitBlock.FORMED, true)
                .modelForState().modelFile(formed).addModel();

        simpleBlockItem(block, unformed);
    }

    private void craftingMonitor(Block block) {
        String name = blockName(block);
        ResourceLocation frontTex = modLoc("block/crafting/" + name);
        ResourceLocation sideTex = modLoc("block/crafting/advanced_crafting_unit");
        trackTextures(frontTex, sideTex);

        ModelFile unformed = models().withExistingParent("block/crafting/" + name, mcLoc("block/cube"))
                .texture("particle", frontTex)
                .texture("north", frontTex)
                .texture("south", sideTex)
                .texture("east", sideTex)
                .texture("west", sideTex)
                .texture("up", sideTex)
                .texture("down", sideTex);

        ModelFile formed = formedModel(name);
        var builder = getVariantBuilder(block);

        for (Direction facing : Direction.values()) {
            var unformedState = builder.partialState()
                    .with(CraftingUnitBlock.FORMED, false)
                    .with(BlockStateProperties.FACING, facing)
                    .modelForState()
                    .modelFile(unformed);

            switch (facing) {
                case DOWN -> unformedState.rotationX(90);
                case UP -> unformedState.rotationX(270);
                case SOUTH -> unformedState.rotationY(180);
                case WEST -> unformedState.rotationY(270);
                case EAST -> unformedState.rotationY(90);
                case NORTH -> {}
            }
            unformedState.addModel();

            builder.partialState()
                    .with(CraftingUnitBlock.FORMED, true)
                    .with(BlockStateProperties.FACING, facing)
                    .modelForState()
                    .modelFile(formed)
                    .addModel();
        }

        simpleBlockItem(block, unformed);
    }

    private void patternProviderBlock() {
        Block block = ModBlocks.ADVANCED_PATTERN_PROVIDER.get();
        String name = blockName(block);

        ResourceLocation baseTex = modLoc("block/provider/" + name);
        ResourceLocation altTex = modLoc("block/provider/" + name + "_alternate");
        ResourceLocation frontTex = modLoc("block/provider/" + name + "_alternate_front");
        ResourceLocation arrowTex = modLoc("block/provider/" + name + "_alternate_arrow");
        trackTextures(baseTex, altTex, frontTex, arrowTex);

        BlockModelBuilder baseModel = models().cubeAll(name, baseTex);
        BlockModelBuilder orientedModel = models().withExistingParent(name + "_oriented", mcLoc("block/cube"))
                .texture("particle", baseTex)
                .texture("down", altTex)
                .texture("up", frontTex)
                .texture("north", arrowTex)
                .texture("south", arrowTex)
                .texture("east", arrowTex)
                .texture("west", arrowTex);

        getVariantBuilder(block).forAllStates(state -> {
            PushDirection dir = state.getValue(AdvancedPatternProviderBlock.PUSH_DIRECTION);
            return switch (dir) {
                case ALL -> rotatedModel(baseModel, 0, 0);
                case UP -> rotatedModel(orientedModel, 0, 0);
                case DOWN -> rotatedModel(orientedModel, 180, 0);
                case NORTH -> rotatedModel(orientedModel, 90, 0);
                case SOUTH -> rotatedModel(orientedModel, 90, 180);
                case EAST -> rotatedModel(orientedModel, 90, 90);
                case WEST -> rotatedModel(orientedModel, 90, 270);
            };
        });

        simpleBlockItem(block, baseModel);
    }

    private void extremeMolecularAssembler() {
        Block block = ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get();
        String name = blockName(block);

        ResourceLocation baseTex = modLoc("block/crafting/" + name);
        ResourceLocation coreOffTex = modLoc("block/crafting/" + name + "_core_off");
        ResourceLocation coreOnTex = modLoc("block/crafting/" + name + "_core_on");
        trackTextures(baseTex, coreOffTex, coreOnTex);

        ResourceLocation parentModel = modLoc("block/crafting/" + name + "_base");
        ModelFile offModel = models().withExistingParent("block/crafting/" + name, parentModel)
                .texture("base", baseTex)
                .texture("core", coreOffTex);

        ModelFile onModel = models().withExistingParent("block/crafting/" + name + "_on", parentModel)
                .texture("base", baseTex)
                .texture("core", coreOnTex);

        getVariantBuilder(block)
                .partialState().with(ExtremeMolecularAssemblerBlock.POWERED, false)
                .modelForState().modelFile(offModel).addModel()
                .partialState().with(ExtremeMolecularAssemblerBlock.POWERED, true)
                .modelForState().modelFile(onModel).addModel();

        simpleBlockItem(block, offModel);
    }

    private ModelFile formedModel(String name) {
        return models().getBuilder("block/crafting/" + name + "_formed").renderType("cutout");
    }

    private void trackTextures(ResourceLocation... textures) {
        for (ResourceLocation texture : textures) {
            if (!models().existingFileHelper.exists(texture, PackType.CLIENT_RESOURCES, ".png", "textures")) {
                models().existingFileHelper.trackGenerated(texture, PackType.CLIENT_RESOURCES, ".png", "textures");
            }
        }
    }

    private static ConfiguredModel[] rotatedModel(ModelFile model, int rotX, int rotY) {
        return ConfiguredModel.builder()
                .modelFile(model)
                .rotationX(rotX)
                .rotationY(rotY)
                .build();
    }

    private static String blockName(Block block) {
        return Objects.requireNonNull(ForgeRegistries.BLOCKS.getKey(block)).getPath();
    }
}
