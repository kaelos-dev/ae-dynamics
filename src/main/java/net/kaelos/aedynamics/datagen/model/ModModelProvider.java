package net.kaelos.aedynamics.datagen.model;

import appeng.api.util.AEColor;
import appeng.api.util.AEColorVariant;
import appeng.block.crafting.CraftingUnitBlock;
import appeng.block.crafting.PushDirection;
import appeng.client.item.StorageCellStateTintSource;
import appeng.client.render.AEColorItemTintSource;
import com.google.gson.JsonObject;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.block.provider.AdvancedPatternProviderBlock;
import net.kaelos.aedynamics.block.unit.AdvancedCraftingUnitType;
import net.kaelos.aedynamics.client.render.AdvancedCraftingUnitModelProvider;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.generators.blockstate.CustomBlockStateModelBuilder;

import java.util.Objects;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, AED.MOD_ID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        registerBlockModels(blockModels);
        registerItemModels(itemModels);
    }

    private void registerBlockModels(BlockModelGenerators blockModels) {
        for (AdvancedCraftingUnitType type : AdvancedCraftingUnitType.values()) {
            if (type == AdvancedCraftingUnitType.MONITOR) {
                registerCraftingMonitor(blockModels, type);
            } else {
                registerCraftingUnit(blockModels, type);
            }
        }

        registerPatternProviderBlock(blockModels);
        registerExtremeMolecularAssembler(blockModels);
    }

    private void registerCraftingUnit(BlockModelGenerators blockModels, AdvancedCraftingUnitType type) {
        Block block = type.getBlock();
        String name = blockName(block);
        Identifier modelId = modLoc("block/crafting/" + name);
        Identifier tex = modLoc("block/crafting/" + name);

        blockModels.modelOutput.accept(modelId, () -> cubeAllModel(tex));

        MultiVariant unformed = BlockModelGenerators.variant(BlockModelGenerators.plainModel(modelId));
        MultiVariant formed = MultiVariant.of(
                new CustomBlockStateModelBuilder.Simple(new AdvancedCraftingUnitModelProvider.Unbaked(type))
        );

        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block)
                        .with(PropertyDispatch.initial(CraftingUnitBlock.FORMED)
                                .select(false, unformed)
                                .select(true, formed))
        );

        registerBlockItem(blockModels, block, modelId);
    }

    private void registerCraftingMonitor(BlockModelGenerators blockModels, AdvancedCraftingUnitType type) {
        Block block = type.getBlock();
        String name = blockName(block);
        Identifier modelId = modLoc("block/crafting/" + name);
        Identifier frontTex = modLoc("block/crafting/" + name);
        Identifier sideTex = modLoc("block/crafting/advanced_crafting_unit");

        blockModels.modelOutput.accept(modelId, () -> cubeModel(frontTex, frontTex, sideTex, sideTex, sideTex, sideTex, sideTex));

        MultiVariant unformed = BlockModelGenerators.variant(BlockModelGenerators.plainModel(modelId));
        MultiVariant formed = MultiVariant.of(
                new CustomBlockStateModelBuilder.Simple(new AdvancedCraftingUnitModelProvider.Unbaked(type))
        );

        var dispatch = PropertyDispatch.initial(CraftingUnitBlock.FORMED, BlockStateProperties.FACING);
        for (Direction facing : Direction.values()) {
            MultiVariant rotatedUnformed = switch (facing) {
                case DOWN -> unformed.with(BlockModelGenerators.X_ROT_90);
                case UP -> unformed.with(BlockModelGenerators.X_ROT_270);
                case SOUTH -> unformed.with(BlockModelGenerators.Y_ROT_180);
                case WEST -> unformed.with(BlockModelGenerators.Y_ROT_270);
                case EAST -> unformed.with(BlockModelGenerators.Y_ROT_90);
                case NORTH -> unformed;
            };
            dispatch.select(false, facing, rotatedUnformed);
            dispatch.select(true, facing, formed);
        }

        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(dispatch));
        registerBlockItem(blockModels, block, modelId);
    }

    private void registerPatternProviderBlock(BlockModelGenerators blockModels) {
        Block block = ModBlocks.ADVANCED_PATTERN_PROVIDER.get();
        String name = blockName(block);

        Identifier baseModelId = modLoc("block/" + name);
        Identifier orientedModelId = modLoc("block/" + name + "_oriented");

        Identifier baseTex = modLoc("block/provider/" + name);
        Identifier altTex = modLoc("block/provider/" + name + "_alternate");
        Identifier frontTex = modLoc("block/provider/" + name + "_alternate_front");
        Identifier arrowTex = modLoc("block/provider/" + name + "_alternate_arrow");

        blockModels.modelOutput.accept(baseModelId, () -> cubeAllModel(baseTex));
        blockModels.modelOutput.accept(orientedModelId, () -> cubeModel(baseTex, arrowTex, arrowTex, arrowTex, arrowTex, frontTex, altTex));

        MultiVariant baseVar = BlockModelGenerators.variant(BlockModelGenerators.plainModel(baseModelId));
        MultiVariant orientedVar = BlockModelGenerators.variant(BlockModelGenerators.plainModel(orientedModelId));

        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block)
                        .with(PropertyDispatch.initial(AdvancedPatternProviderBlock.PUSH_DIRECTION)
                                .select(PushDirection.ALL, baseVar)
                                .select(PushDirection.UP, orientedVar)
                                .select(PushDirection.DOWN, orientedVar.with(BlockModelGenerators.X_ROT_180))
                                .select(PushDirection.NORTH, orientedVar.with(BlockModelGenerators.X_ROT_90))
                                .select(PushDirection.SOUTH, orientedVar.with(BlockModelGenerators.X_ROT_90).with(BlockModelGenerators.Y_ROT_180))
                                .select(PushDirection.EAST, orientedVar.with(BlockModelGenerators.X_ROT_90).with(BlockModelGenerators.Y_ROT_90))
                                .select(PushDirection.WEST, orientedVar.with(BlockModelGenerators.X_ROT_90).with(BlockModelGenerators.Y_ROT_270)))
        );

        registerBlockItem(blockModels, block, baseModelId);
    }

    private void registerExtremeMolecularAssembler(BlockModelGenerators blockModels) {
        Block block = ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get();
        String name = blockName(block);
        Identifier modelId = modLoc("block/crafting/" + name);
        Identifier baseTex = modLoc("block/crafting/" + name);

        blockModels.modelOutput.accept(modelId, () -> {
            JsonObject json = new JsonObject();
            json.addProperty("parent", modLoc("block/crafting/" + name + "_base").toString());
            json.addProperty("render_type", "minecraft:translucent");
            JsonObject textures = new JsonObject();
            textures.addProperty("0", baseTex.toString());
            textures.addProperty("particle", baseTex.toString());
            json.add("textures", textures);
            return json;
        });

        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block, BlockModelGenerators.variant(BlockModelGenerators.plainModel(modelId)))
        );
        registerBlockItem(blockModels, block, modelId);
    }

    private void registerBlockItem(BlockModelGenerators blockModels, Block block, Identifier parentBlockModel) {
        Item item = block.asItem();
        Identifier itemModelId = modLoc("item/" + itemName(item));
        blockModels.modelOutput.accept(itemModelId, () -> parentModel(parentBlockModel));
        blockModels.itemModelOutput.accept(item, ItemModelUtils.plainModel(itemModelId));
    }

    private void registerItemModels(ItemModelGenerators itemModels) {
        registerGroup(itemModels, ModItems.ItemGroup.RESOURCES, "resources");
        registerGroup(itemModels, ModItems.ItemGroup.COMPONENT, "component");
        registerGroup(itemModels, ModItems.ItemGroup.CELL, "cell");
        registerGroup(itemModels, ModItems.ItemGroup.CARD, "card");

        registerFlatItem(itemModels, ModItems.EXTREME_PATTERN.get(), "pattern");

        // Advanced Pattern Provider Part item
        Item providerPart = ModItems.ADVANCED_PATTERN_PROVIDER.get();
        Identifier providerItemModel = modLoc("item/" + itemName(providerPart));
        itemModels.modelOutput.accept(providerItemModel, () -> {
            JsonObject json = new JsonObject();
            json.addProperty("parent", ae2Loc("item/cable_interface").toString());
            JsonObject textures = new JsonObject();
            textures.addProperty("sides", modLoc("part/advanced_pattern_provider_sides").toString());
            textures.addProperty("back", modLoc("part/advanced_pattern_provider_back").toString());
            textures.addProperty("front", modLoc("part/advanced_pattern_provider").toString());
            json.add("textures", textures);
            return json;
        });
        itemModels.itemModelOutput.accept(providerPart, ItemModelUtils.plainModel(providerItemModel));

        // Extreme Pattern Terminal item
        Item terminalPart = ModItems.EXTREME_PATTERN_TERMINAL.get();
        Identifier terminalItemModel = modLoc("item/" + itemName(terminalPart));
        itemModels.modelOutput.accept(terminalItemModel, () -> {
            JsonObject json = new JsonObject();
            json.addProperty("parent", ae2Loc("item/display_base").toString());
            JsonObject textures = new JsonObject();
            textures.addProperty("front_base", modLoc("part/monitor_front").toString());
            textures.addProperty("sides", modLoc("part/monitor_sides").toString());
            textures.addProperty("back", modLoc("part/monitor_back").toString());
            textures.addProperty("front_bright", modLoc("part/extreme_pattern_encoding_terminal_bright").toString());
            textures.addProperty("front_medium", modLoc("part/extreme_pattern_encoding_terminal_medium").toString());
            textures.addProperty("front_dark", modLoc("part/extreme_pattern_encoding_terminal_dark").toString());
            json.add("textures", textures);
            return json;
        });
        itemModels.itemModelOutput.accept(terminalPart, ItemModelUtils.tintedModel(
                terminalItemModel,
                ItemModelUtils.constantTint(-1),
                new AEColorItemTintSource(AEColor.TRANSPARENT, AEColorVariant.DARK),
                new AEColorItemTintSource(AEColor.TRANSPARENT, AEColorVariant.MEDIUM),
                new AEColorItemTintSource(AEColor.TRANSPARENT, AEColorVariant.BRIGHT),
                new AEColorItemTintSource(AEColor.TRANSPARENT, AEColorVariant.MEDIUM_BRIGHT)
        ));
    }

    private void registerGroup(ItemModelGenerators itemModels, ModItems.ItemGroup group, String folder) {
        for (Item item : ModItems.getGroup(group)) {
            if (group == ModItems.ItemGroup.CELL
                    && item != ModItems.ADVANCED_ITEM_CELL_HOUSING.get()
                    && item != ModItems.ADVANCED_FLUID_CELL_HOUSING.get()) {
                registerStorageCell(itemModels, item, folder);
            } else {
                registerFlatItem(itemModels, item, folder);
            }
        }
    }

    private void registerFlatItem(ItemModelGenerators itemModels, Item item, String folder) {
        String name = itemName(item);
        Identifier modelId = modLoc("item/" + name);
        Identifier tex = modLoc("item/" + folder + "/" + name);

        itemModels.modelOutput.accept(modelId, () -> {
            JsonObject json = new JsonObject();
            json.addProperty("parent", "minecraft:item/generated");
            JsonObject textures = new JsonObject();
            textures.addProperty("layer0", tex.toString());
            json.add("textures", textures);
            return json;
        });
        itemModels.itemModelOutput.accept(item, ItemModelUtils.plainModel(modelId));
    }

    private void registerStorageCell(ItemModelGenerators itemModels, Item item, String folder) {
        String name = itemName(item);
        Identifier modelId = modLoc("item/" + name);
        Identifier tex = modLoc("item/" + folder + "/" + name);

        itemModels.modelOutput.accept(modelId, () -> {
            JsonObject json = new JsonObject();
            json.addProperty("parent", "minecraft:item/generated");
            JsonObject textures = new JsonObject();
            textures.addProperty("layer0", tex.toString());
            textures.addProperty("layer1", ae2Loc("item/storage_cell_led").toString());
            json.add("textures", textures);
            return json;
        });
        itemModels.itemModelOutput.accept(item, ItemModelUtils.tintedModel(
                modelId,
                ItemModelUtils.constantTint(-1),
                new StorageCellStateTintSource()
        ));
    }

    private static JsonObject cubeAllModel(Identifier allTex) {
        JsonObject json = new JsonObject();
        json.addProperty("parent", "minecraft:block/cube_all");
        JsonObject textures = new JsonObject();
        textures.addProperty("all", allTex.toString());
        json.add("textures", textures);
        return json;
    }

    private static JsonObject cubeModel(
            Identifier particle, Identifier north, Identifier south,
            Identifier east, Identifier west, Identifier up, Identifier down
    ) {
        JsonObject json = new JsonObject();
        json.addProperty("parent", "minecraft:block/cube");
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", particle.toString());
        textures.addProperty("north", north.toString());
        textures.addProperty("south", south.toString());
        textures.addProperty("east", east.toString());
        textures.addProperty("west", west.toString());
        textures.addProperty("up", up.toString());
        textures.addProperty("down", down.toString());
        json.add("textures", textures);
        return json;
    }

    private static JsonObject parentModel(Identifier parent) {
        JsonObject json = new JsonObject();
        json.addProperty("parent", parent.toString());
        return json;
    }

    private static Identifier modLoc(String path) {
        return Identifier.fromNamespaceAndPath(AED.MOD_ID, path);
    }

    private static Identifier ae2Loc(String path) {
        return Identifier.fromNamespaceAndPath("ae2", path);
    }

    private static String blockName(Block block) {
        return Objects.requireNonNull(BuiltInRegistries.BLOCK.getKey(block)).getPath();
    }

    private static String itemName(Item item) {
        return Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)).getPath();
    }
}
