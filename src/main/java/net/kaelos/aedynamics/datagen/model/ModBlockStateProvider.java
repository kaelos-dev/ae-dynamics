package net.kaelos.aedynamics.datagen.model;

import appeng.block.crafting.CraftingUnitBlock;
import appeng.block.crafting.PushDirection;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.block.crafting.AdvancedCraftingUnitType;
import net.kaelos.aedynamics.block.crafting.AdvancedPatternProviderBlock;
import net.kaelos.aedynamics.block.crafting.ExtremeMolecularAssemblerBlock;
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
        String nameBlock = Objects.requireNonNull(ForgeRegistries.BLOCKS.getKey(block)).getPath();
        ResourceLocation texture = modLoc("block/crafting/" + nameBlock);

        // Allow datagen to succeed before custom accelerator textures are added
        if (!models().existingFileHelper.exists(texture, PackType.CLIENT_RESOURCES, ".png", "textures")) {
            models().existingFileHelper.trackGenerated(texture, PackType.CLIENT_RESOURCES, ".png", "textures");
        }

        ModelFile unformedModel = models().cubeAll(
                "block/crafting/" + nameBlock,
                texture
        );

        ModelFile formedModel = models().getBuilder("block/crafting/" + nameBlock + "_formed")
                .renderType("cutout");

        getVariantBuilder(block)
                .partialState().with(CraftingUnitBlock.FORMED, false)
                .modelForState().modelFile(unformedModel).addModel()
                .partialState().with(CraftingUnitBlock.FORMED, true)
                .modelForState().modelFile(formedModel).addModel();

        simpleBlockItem(block, unformedModel);
    }

    private void craftingMonitor(Block block) {
        String nameBlock = Objects.requireNonNull(ForgeRegistries.BLOCKS.getKey(block)).getPath();
        ResourceLocation frontTex = modLoc("block/crafting/" + nameBlock);
        ResourceLocation sideTex = modLoc("block/crafting/advanced_crafting_unit");

        if (!models().existingFileHelper.exists(frontTex, PackType.CLIENT_RESOURCES, ".png", "textures")) {
            models().existingFileHelper.trackGenerated(frontTex, PackType.CLIENT_RESOURCES, ".png", "textures");
        }

        ModelFile unformedModel = models().withExistingParent("block/crafting/" + nameBlock, mcLoc("block/cube"))
                .texture("particle", frontTex)
                .texture("north", frontTex)
                .texture("south", sideTex)
                .texture("east", sideTex)
                .texture("west", sideTex)
                .texture("up", sideTex)
                .texture("down", sideTex);

        ModelFile formedModel = models().getBuilder("block/crafting/" + nameBlock + "_formed")
                .renderType("cutout");

        var builder = getVariantBuilder(block);
        for (Direction facing : Direction.values()) {
            var unformedState = builder.partialState()
                    .with(CraftingUnitBlock.FORMED, false)
                    .with(BlockStateProperties.FACING, facing)
                    .modelForState()
                    .modelFile(unformedModel);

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
                    .modelFile(formedModel)
                    .addModel();
        }

        simpleBlockItem(block, unformedModel);
    }

    private void patternProviderBlock() {
        Block block = ModBlocks.ADVANCED_PATTERN_PROVIDER.get();
        String nameBlock = Objects.requireNonNull(ForgeRegistries.BLOCKS.getKey(block)).getPath();

        ResourceLocation baseTex = ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "block/provider/" + nameBlock);
        ResourceLocation altTex = ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "block/provider/" + nameBlock + "_alternate");
        ResourceLocation frontTex = ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "block/provider/" + nameBlock + "_alternate_front");
        ResourceLocation arrowTex = ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "block/provider/" + nameBlock + "_alternate_arrow");

        BlockModelBuilder advancedPatternProviderModel = models().cubeAll(nameBlock, baseTex);

        BlockModelBuilder advancedPatternProviderOrientedModel = models().withExistingParent(nameBlock + "_oriented", mcLoc("block/cube"))
                .texture("particle", baseTex)
                .texture("down", altTex)
                .texture("up", frontTex)
                .texture("north", arrowTex)
                .texture("south", arrowTex)
                .texture("east", arrowTex)
                .texture("west", arrowTex);

        getVariantBuilder(block).forAllStates(state -> {
            PushDirection pushDirection = state.getValue(AdvancedPatternProviderBlock.PUSH_DIRECTION);

            return switch (pushDirection) {
                case ALL -> ConfiguredModel.builder()
                        .modelFile(advancedPatternProviderModel)
                        .build();
                case DOWN -> ConfiguredModel.builder()
                        .modelFile(advancedPatternProviderOrientedModel)
                        .rotationX(180)
                        .build();
                case EAST -> ConfiguredModel.builder()
                        .modelFile(advancedPatternProviderOrientedModel)
                        .rotationX(90)
                        .rotationY(90)
                        .build();
                case NORTH -> ConfiguredModel.builder()
                        .modelFile(advancedPatternProviderOrientedModel)
                        .rotationX(90)
                        .build();
                case SOUTH -> ConfiguredModel.builder()
                        .modelFile(advancedPatternProviderOrientedModel)
                        .rotationX(90)
                        .rotationY(180)
                        .build();
                case UP -> ConfiguredModel.builder()
                        .modelFile(advancedPatternProviderOrientedModel)
                        .build();
                case WEST -> ConfiguredModel.builder()
                        .modelFile(advancedPatternProviderOrientedModel)
                        .rotationX(90)
                        .rotationY(270)
                        .build();
            };
        });

        simpleBlockItem(block, advancedPatternProviderModel);
    }

    private void extremeMolecularAssembler() {
        Block block = ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get();
        String nameBlock = Objects.requireNonNull(ForgeRegistries.BLOCKS.getKey(block)).getPath();

        ResourceLocation baseTex = modLoc("block/crafting/" + nameBlock);
        ResourceLocation coreOffTex = modLoc("block/crafting/" + nameBlock + "_core_off");
        ResourceLocation coreOnTex = modLoc("block/crafting/" + nameBlock + "_core_on");

        for (ResourceLocation tex : new ResourceLocation[]{baseTex, coreOffTex, coreOnTex}) {
            if (!models().existingFileHelper.exists(tex, PackType.CLIENT_RESOURCES, ".png", "textures")) {
                models().existingFileHelper.trackGenerated(tex, PackType.CLIENT_RESOURCES, ".png", "textures");
            }
        }

        ResourceLocation parentModel = modLoc("block/crafting/" + nameBlock + "_base");
        ModelFile offModel = models().withExistingParent("block/crafting/" + nameBlock, parentModel)
                .texture("base", baseTex)
                .texture("core", coreOffTex);

        ModelFile onModel = models().withExistingParent("block/crafting/" + nameBlock + "_on", parentModel)
                .texture("base", baseTex)
                .texture("core", coreOnTex);

        getVariantBuilder(block)
                .partialState().with(ExtremeMolecularAssemblerBlock.POWERED, false)
                .modelForState().modelFile(offModel).addModel()
                .partialState().with(ExtremeMolecularAssemblerBlock.POWERED, true)
                .modelForState().modelFile(onModel).addModel();

        simpleBlockItem(block, offModel);
    }
}
