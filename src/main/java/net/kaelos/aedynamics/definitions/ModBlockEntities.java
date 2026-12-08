package net.kaelos.aedynamics.definitions;

import appeng.block.AEBaseEntityBlock;
import appeng.blockentity.AEBaseBlockEntity;
import appeng.blockentity.ClientTickingBlockEntity;
import appeng.blockentity.ServerTickingBlockEntity;
import appeng.blockentity.crafting.CraftingBlockEntity;
import appeng.blockentity.crafting.CraftingMonitorBlockEntity;
import com.google.common.base.Preconditions;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.entity.crafting.molecularassembler.ExtremeMolecularAssemblerBlockEntity;
import net.kaelos.aedynamics.entity.crafting.provider.AdvancedPatternProviderBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

@SuppressWarnings("unused")
public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AED.MOD_ID);

    // ==================== Crafting ====================
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CraftingBlockEntity>> ADVANCED_CRAFTING_UNITS = create(
            "advanced_crafting_units",
            CraftingBlockEntity.class,
            CraftingBlockEntity::new,
            ModBlocks.ADVANCED_CRAFTING_UNIT,
            ModBlocks.CRAFTING_ACCELERATOR_9X,
            ModBlocks.CRAFTING_ACCELERATOR_81X,
            ModBlocks.CRAFTING_ACCELERATOR_729X,
            ModBlocks.CRAFTING_STORAGE_1M,
            ModBlocks.CRAFTING_STORAGE_4M,
            ModBlocks.CRAFTING_STORAGE_16M,
            ModBlocks.CRAFTING_STORAGE_64M,
            ModBlocks.CRAFTING_STORAGE_256M
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CraftingMonitorBlockEntity>> ADVANCED_CRAFTING_MONITOR = create(
            "advanced_crafting_monitor",
            CraftingMonitorBlockEntity.class,
            CraftingMonitorBlockEntity::new,
            ModBlocks.ADVANCED_CRAFTING_MONITOR
    );

    // ==================== Pattern Provider ====================
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AdvancedPatternProviderBlockEntity>> ADVANCED_PATTERN_PROVIDER_BE = create(
            "advanced_pattern_provider_be",
            AdvancedPatternProviderBlockEntity.class,
            AdvancedPatternProviderBlockEntity::new,
            ModBlocks.ADVANCED_PATTERN_PROVIDER
    );

    // ==================== Extreme ====================
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExtremeMolecularAssemblerBlockEntity>> EXTREME_MOLECULAR_ASSEMBLER_BE = create(
            "extreme_molecular_assembler",
            ExtremeMolecularAssemblerBlockEntity.class,
            ExtremeMolecularAssemblerBlockEntity::new,
            ModBlocks.EXTREME_MOLECULAR_ASSEMBLER
    );

    // ==================== Register ====================
    @SuppressWarnings({"DataFlowIssue", "unchecked"})
    @SafeVarargs
    public static <T extends AEBaseBlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> create(
            String id,
            Class<T> entityClass,
            BlockEntityFactory<T> factory,
            DeferredHolder<Block, ? extends AEBaseEntityBlock<?>>... blockObjects
    ) {
        Preconditions.checkArgument(blockObjects.length > 0, "Must provide at least one block!");

        return BLOCK_ENTITIES.register(id, () -> {
            AEBaseEntityBlock<?>[] blocks = Arrays.stream(blockObjects)
                    .map(DeferredHolder::get)
                    .toArray(AEBaseEntityBlock[]::new);

            AtomicReference<BlockEntityType<T>> typeHolder = new AtomicReference<>();
            BlockEntityType.BlockEntitySupplier<T> supplier = (blockPos, blockState) ->
                    factory.create(typeHolder.get(), blockPos, blockState);

            BlockEntityType<T> type = BlockEntityType.Builder.of(supplier, blocks).build(null);
            typeHolder.set(type);

            AEBaseBlockEntity.registerBlockEntityItem(type, blocks[0].asItem());

            BlockEntityTicker<T> serverTicker = null;
            if (ServerTickingBlockEntity.class.isAssignableFrom(entityClass)) {
                serverTicker = (level, pos, state, entity) -> ((ServerTickingBlockEntity) entity).serverTick();
            }

            BlockEntityTicker<T> clientTicker = null;
            if (ClientTickingBlockEntity.class.isAssignableFrom(entityClass)) {
                clientTicker = (level, pos, state, entity) -> ((ClientTickingBlockEntity) entity).clientTick();
            }

            for (var block : blocks) {
                AEBaseEntityBlock<T> baseBlock = (AEBaseEntityBlock<T>) block;
                baseBlock.setBlockEntity(entityClass, type, clientTicker, serverTicker);
            }

            return type;
        });
    }

    public interface BlockEntityFactory<T extends AEBaseBlockEntity> {
        T create(BlockEntityType<T> type, BlockPos pos, BlockState state);
    }

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }

    private ModBlockEntities() {}
}
