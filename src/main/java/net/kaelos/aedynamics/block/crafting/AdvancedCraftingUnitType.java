package net.kaelos.aedynamics.block.crafting;

import appeng.block.crafting.ICraftingUnitType;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public enum AdvancedCraftingUnitType implements ICraftingUnitType {
    UNIT(0, 0, "advanced_crafting_unit"),
    MONITOR(0, 0, "advanced_crafting_monitor"),
    ACCELERATOR_9X(0, 9, "crafting_accelerator_9x"),
    ACCELERATOR_81X(0, 81, "crafting_accelerator_81x"),
    ACCELERATOR_729X(0, 729, "crafting_accelerator_729x"),
    STORAGE_1M(1024, 0, "crafting_storage_1m"),
    STORAGE_4M(4096, 0, "crafting_storage_4m"),
    STORAGE_16M(16384, 0, "crafting_storage_16m"),
    STORAGE_64M(65536, 0, "crafting_storage_64m"),
    STORAGE_256M(262144, 0, "crafting_storage_256m");

    private final int storageKb;
    private final int acceleratorThreads;
    private final String id;

    AdvancedCraftingUnitType(int storageKb, int acceleratorThreads, String id) {
        this.storageKb = storageKb;
        this.acceleratorThreads = acceleratorThreads;
        this.id = id;
    }

    @Override
    public long getStorageBytes() {
        return 1024L * this.storageKb;
    }

    @Override
    public int getAcceleratorThreads() {
        return this.acceleratorThreads;
    }

    public String getId() {
        return this.id;
    }

    public Block getBlock() {
        var definition = switch (this) {
            case UNIT -> ModBlocks.ADVANCED_CRAFTING_UNIT;
            case MONITOR -> ModBlocks.ADVANCED_CRAFTING_MONITOR;
            case ACCELERATOR_9X -> ModBlocks.CRAFTING_ACCELERATOR_9X;
            case ACCELERATOR_81X -> ModBlocks.CRAFTING_ACCELERATOR_81X;
            case ACCELERATOR_729X -> ModBlocks.CRAFTING_ACCELERATOR_729X;
            case STORAGE_1M -> ModBlocks.CRAFTING_STORAGE_1M;
            case STORAGE_4M -> ModBlocks.CRAFTING_STORAGE_4M;
            case STORAGE_16M -> ModBlocks.CRAFTING_STORAGE_16M;
            case STORAGE_64M -> ModBlocks.CRAFTING_STORAGE_64M;
            case STORAGE_256M -> ModBlocks.CRAFTING_STORAGE_256M;
        };

        return definition.get();
    }

    @Override
    public Item getItemFromType() {
        return this.getBlock().asItem();
    }
}
