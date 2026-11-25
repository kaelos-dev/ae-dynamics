package net.kaelos.aedynamics.helpers.patternprovider;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IManagedGridNode;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.filter.IAEItemFilter;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class AdvancedPatternProviderLogic extends PatternProviderLogic {
    public static final int BASE_PATTERN_SLOTS = 18;
    public static final int SLOTS_PER_EXPANSION_CARD = 9;
    public static final int MAX_UPGRADES = 2;
    public static final int MAX_PATTERN_SLOTS = BASE_PATTERN_SLOTS + (MAX_UPGRADES * SLOTS_PER_EXPANSION_CARD);

    private static final String NBT_UPGRADES = "upgrades";
    private static final String LEGACY_NBT_UPGRADES = "AdvancedUpgrades";
    private static final String LEGACY_NBT_PATTERNS = "AdvancedPatterns";

    private final IUpgradeInventory upgrades;
    private final AdvancedPatternProviderLogicHost host;

    public AdvancedPatternProviderLogic(IManagedGridNode mainNode, AdvancedPatternProviderLogicHost host) {
        super(mainNode, host, MAX_PATTERN_SLOTS);
        this.host = host;

        this.upgrades = UpgradeInventories.forMachine(
                ModBlocks.ADVANCED_PATTERN_PROVIDER.get(),
                MAX_UPGRADES,
                this::onUpgradesChanged
        );

        if (getPatternInv() instanceof AppEngInternalInventory patternInv) {
            patternInv.setFilter(new IAEItemFilter() {
                @Override
                public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                    return slot < getMaxActiveSlots() && PatternDetailsHelper.isEncodedPattern(stack);
                }
            });
        }
    }

    public int getMaxActiveSlots() {
        int expansionCards = this.upgrades.getInstalledUpgrades(ModItems.EXPANSION_CARD.get());
        return Math.min(MAX_PATTERN_SLOTS, BASE_PATTERN_SLOTS + (expansionCards * SLOTS_PER_EXPANSION_CARD));
    }

    private void onUpgradesChanged() {
        this.host.saveChanges();

        var be = this.host.getBlockEntity();
        if (be == null) {
            return;
        }

        Level level = be.getLevel();
        BlockPos pos = be.getBlockPos();

        if (level == null || level.isClientSide()) {
            return;
        }

        int maxActiveSlots = getMaxActiveSlots();
        InternalInventory patternInv = getPatternInv();

        boolean inventoryChanged = false;
        for (int i = maxActiveSlots; i < patternInv.size(); i++) {
            ItemStack stack = patternInv.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Block.popResource(level, pos, stack);
                patternInv.setItemDirect(i, ItemStack.EMPTY);
                inventoryChanged = true;
            }
        }

        if (inventoryChanged) {
            this.updatePatterns();
        }
    }

    public IUpgradeInventory getUpgrades() {
        return this.upgrades;
    }

    @Override
    public void writeToNBT(CompoundTag data) {
        super.writeToNBT(data);
        this.upgrades.writeToNBT(data, NBT_UPGRADES);
    }

    @Override
    public void readFromNBT(CompoundTag data) {
        super.readFromNBT(data);
        if (data.contains(NBT_UPGRADES)) {
            this.upgrades.readFromNBT(data, NBT_UPGRADES);
        } else if (data.contains(LEGACY_NBT_UPGRADES)) {
            this.upgrades.readFromNBT(data, LEGACY_NBT_UPGRADES);
        }

        // Migrate legacy pattern storage if present and new inventory is empty
        if (data.contains(LEGACY_NBT_PATTERNS, Tag.TAG_LIST) && getPatternInv().isEmpty()) {
            ListTag patternList = data.getList(LEGACY_NBT_PATTERNS, Tag.TAG_COMPOUND);
            InternalInventory patternInv = getPatternInv();
            for (int i = 0; i < patternList.size(); i++) {
                CompoundTag itemTag = patternList.getCompound(i);
                int slot = itemTag.getInt("Slot");
                if (slot >= 0 && slot < patternInv.size()) {
                    patternInv.setItemDirect(slot, ItemStack.of(itemTag));
                }
            }
        }
    }

    @Override
    public void addDrops(List<ItemStack> drops) {
        super.addDrops(drops);
        for (int i = 0; i < this.upgrades.size(); i++) {
            ItemStack stack = this.upgrades.getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }
    }

    @Override
    public void clearContent() {
        super.clearContent();
        this.upgrades.clear();
    }
}
