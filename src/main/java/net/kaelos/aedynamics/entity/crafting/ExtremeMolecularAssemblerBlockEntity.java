package net.kaelos.aedynamics.entity.crafting;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.implementations.IPowerChannelState;
import appeng.api.implementations.blockentities.ICraftingMachine;
import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.util.AECableType;
import appeng.blockentity.grid.AENetworkInvBlockEntity;
import appeng.capabilities.Capabilities;
import appeng.core.definitions.AEItems;
import appeng.crafting.CraftingEvent;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.FilteredInternalInventory;
import appeng.util.inv.filter.IAEItemFilter;
import net.kaelos.aedynamics.compat.avaritia.ExtremeRecipeHelper;
import net.kaelos.aedynamics.config.ModConfig;
import net.kaelos.aedynamics.crafting.pattern.ExtremePatternDetails;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ExtremeMolecularAssemblerBlockEntity extends AENetworkInvBlockEntity
        implements IUpgradeableObject, IGridTickable, ICraftingMachine, IPowerChannelState {

    public static final int OUTPUT_SLOT = ExtremeRecipeHelper.GRID_SLOTS;
    private static final int TOTAL_SLOTS = ExtremeRecipeHelper.GRID_SLOTS + 1;
    private static final int MAX_UPGRADES = 5;

    private final CraftingContainer craftingInv = ExtremeRecipeHelper.createGridContainer();
    private final AppEngInternalInventory gridInv = new AppEngInternalInventory(this, TOTAL_SLOTS, 64);
    private final InternalInventory gridInvExt = new FilteredInternalInventory(this.gridInv, new OutputExtractFilter());
    private final IUpgradeInventory upgrades;

    private boolean isPowered = false;

    @Nullable
    private Direction pushDirection = null;
    private ItemStack myPattern = ItemStack.EMPTY;

    @Nullable
    private ExtremePatternDetails myPlan = null;
    private int pendingBatchCount = 0;
    private double progress = 0;

    public ExtremeMolecularAssemblerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.getMainNode().addService(IGridTickable.class, this);
        this.upgrades = UpgradeInventories.forMachine(ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get(), MAX_UPGRADES, this::saveChanges);
    }

    @Override
    public PatternContainerGroup getCraftingMachineInfo() {
        var name = hasCustomName() ? getCustomName() : ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get().getName();
        return new PatternContainerGroup(AEItemKey.of(ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get()), name, List.of());
    }

    @Override
    public boolean acceptsPlans() {
        return true;
    }

    @Override
    public boolean pushPattern(IPatternDetails patternDetails, KeyCounter[] table, Direction where) {
        if (!(patternDetails instanceof ExtremePatternDetails extremePlan)) {
            return false;
        }

        if (table.length != extremePlan.getInputs().length) {
            return false;
        }

        // Batch identical pushes when Molecular Stack Card is installed
        if (this.myPlan != null) {
            return tryBatchPush(extremePlan, table, where);
        }

        if (!this.gridInv.isEmpty()) {
            return false;
        }

        for (int i = 0; i < table.length; i++) {
            var entry = table[i].getFirstEntry();
            if (entry == null || !(entry.getKey() instanceof AEItemKey itemKey)) {
                this.gridInv.clear();
                return false;
            }
            this.gridInv.setItemDirect(extremePlan.getInputSlot(i), itemKey.toStack(1));
        }

        this.myPlan = extremePlan;
        this.myPattern = extremePlan.getDefinition().toStack();
        this.pushDirection = where;
        this.pendingBatchCount = 1;
        this.progress = 0;
        this.saveChanges();
        wakeUp();
        return true;
    }

    private boolean tryBatchPush(ExtremePatternDetails extremePlan, KeyCounter[] table, Direction where) {
        if (this.upgrades.getInstalledUpgrades(ModItems.MOLECULAR_STACK_CARD.get()) <= 0) {
            return false;
        }

        if (this.pushDirection != where || !this.gridInv.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
            return false;
        }

        if (!extremePlan.equals(this.myPlan)) {
            return false;
        }

        int currentBatch = Math.max(1, this.pendingBatchCount);
        int maxBatch = getMaxBatchForPlan(extremePlan);
        if (currentBatch >= maxBatch) {
            return false;
        }

        // Verify every incoming ingredient matches the existing slot and fits in the stack
        for (int i = 0; i < table.length; i++) {
            var entry = table[i].getFirstEntry();
            if (entry == null || !(entry.getKey() instanceof AEItemKey itemKey)) {
                return false;
            }

            ItemStack existing = this.gridInv.getStackInSlot(extremePlan.getInputSlot(i));
            if (existing.isEmpty() || !itemKey.matches(existing) || existing.getCount() >= existing.getMaxStackSize()) {
                return false;
            }
        }

        for (int i = 0; i < table.length; i++) {
            int slot = extremePlan.getInputSlot(i);
            ItemStack existing = this.gridInv.getStackInSlot(slot);
            existing.grow(1);
            this.gridInv.setItemDirect(slot, existing);
        }

        this.pendingBatchCount = currentBatch + 1;
        this.saveChanges();
        return true;
    }

    private int getMaxBatchForPlan(ExtremePatternDetails plan) {
        int configMax = ModConfig.ASSEMBLER_MOLECULAR_STACK_MAX_BATCH.get();
        var outputs = plan.getOutputs();
        if (outputs.length > 0 && outputs[0].what() instanceof AEItemKey outKey) {
            int maxStack = Math.max(1, outKey.getMaxStackSize());
            int perCraft = (int) Math.max(1, outputs[0].amount());
            int craftsPerStack = Math.max(1, maxStack / perCraft);
            // Keep a single cycle within 8 stacks so PatternProvider's 9-slot return inventory never overflows
            return Math.min(configMax, craftsPerStack * 8);
        }
        return configMax;
    }

    private void wakeUp() {
        getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
    }

    private boolean hasWork() {
        return this.myPlan != null || !this.gridInv.getStackInSlot(OUTPUT_SLOT).isEmpty();
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(1, 1, !hasWork(), false);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (!this.gridInv.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
            pushOut(this.gridInv.getStackInSlot(OUTPUT_SLOT));
            if (this.gridInv.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
                this.saveChanges();
            }

            if (this.myPlan == null) {
                ejectRemainders();
            }
            return hasWork() ? TickRateModulation.URGENT : TickRateModulation.SLEEP;
        }

        if (this.myPlan == null) {
            return TickRateModulation.SLEEP;
        }

        if (!this.getMainNode().isActive()) {
            return TickRateModulation.IDLE;
        }

        var grid = this.getMainNode().getGrid();
        if (grid == null) {
            return TickRateModulation.IDLE;
        }

        if (this.upgrades.getInstalledUpgrades(ModItems.QUANTUM_SPEED_CARD.get()) > 0) {
            int batch = Math.max(1, this.pendingBatchCount);
            double basePower = ModConfig.ASSEMBLER_QUANTUM_SPEED_POWER.get();
            double requiredPower = basePower + (batch - 1) * (basePower * 0.25);

            if (requiredPower <= 0) {
                this.progress = 100.0;
            } else {
                double remainingFraction = Math.max(0.0, (100.0 - this.progress) / 100.0);
                double neededNow = Math.max(1.0, requiredPower * remainingFraction);
                double extracted = grid.getEnergyService().extractAEPower(neededNow, Actionable.MODULATE, PowerMultiplier.CONFIG);
                if (extracted >= neededNow - 0.01) {
                    this.progress = 100.0;
                } else if (extracted > 0) {
                    this.progress += (extracted / requiredPower) * 100.0;
                }
            }
        } else {
            int speed;
            double tax;
            switch (this.upgrades.getInstalledUpgrades(AEItems.SPEED_CARD)) {
                case 1 -> { speed = 13; tax = 1.3; }
                case 2 -> { speed = 17; tax = 1.7; }
                case 3 -> { speed = 20; tax = 2.0; }
                case 4 -> { speed = 25; tax = 2.5; }
                case 5 -> { speed = 50; tax = 5.0; }
                default -> { speed = 10; tax = 1.0; }
            }

            double extracted = grid.getEnergyService().extractAEPower(
                    ticksSinceLastCall * speed * tax,
                    Actionable.MODULATE,
                    PowerMultiplier.CONFIG
            );
            this.progress += (int) (extracted / tax);
        }

        if (this.progress >= 100.0) {
            completeBatchedCraft();
        }

        return hasWork() ? TickRateModulation.URGENT : TickRateModulation.SLEEP;
    }

    private void completeBatchedCraft() {
        if (this.myPlan == null || this.level == null) {
            return;
        }

        for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
            ItemStack stack = this.gridInv.getStackInSlot(i);
            this.craftingInv.setItem(i, stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
        }

        ItemStack singleOutput = this.myPlan.assemble(this.craftingInv, this.level);
        if (singleOutput.isEmpty()) {
            finishPlan();
            return;
        }

        int totalCrafts = Math.max(1, this.pendingBatchCount);
        int perCraft = Math.max(1, singleOutput.getCount());
        int maxCraftsPerPush = Math.max(1, singleOutput.getMaxStackSize() / perCraft);
        var remainders = this.myPlan.getRemainingItems(this.craftingInv);

        while (totalCrafts > 0 && this.gridInv.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
            int chunkCrafts = Math.min(totalCrafts, maxCraftsPerPush);
            ItemStack batchOutput = singleOutput.copyWithCount(chunkCrafts * perCraft);
            CraftingEvent.fireAutoCraftingEvent(this.level, this.myPlan, batchOutput, this.craftingInv);

            pushOut(batchOutput);

            for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
                ItemStack existing = this.gridInv.getStackInSlot(i);
                if (!existing.isEmpty()) {
                    existing.shrink(chunkCrafts);
                    this.gridInv.setItemDirect(i, existing.isEmpty() ? ItemStack.EMPTY : existing);
                }

                ItemStack rem = i < remainders.size() ? remainders.get(i) : ItemStack.EMPTY;
                if (!rem.isEmpty()) {
                    pushRemainderBatch(rem, chunkCrafts);
                }
            }

            totalCrafts -= chunkCrafts;
        }

        this.pendingBatchCount = totalCrafts;
        if (this.pendingBatchCount <= 0) {
            finishPlan();
        } else {
            this.saveChanges();
        }
    }

    private void pushRemainderBatch(ItemStack singleRemainder, int craftCount) {
        int remaining = craftCount * singleRemainder.getCount();
        int maxStackSize = Math.max(1, singleRemainder.getMaxStackSize());
        while (remaining > 0) {
            int chunk = Math.min(remaining, maxStackSize);
            ItemStack stack = singleRemainder.copyWithCount(chunk);
            ItemStack leftover = (this.pushDirection != null) ? pushTo(stack, this.pushDirection) : stack;
            if (!leftover.isEmpty()) {
                for (Direction d : Direction.values()) {
                    leftover = pushTo(leftover, d);
                    if (leftover.isEmpty()) {
                        break;
                    }
                }

                if (!leftover.isEmpty() && this.level != null && !this.level.isClientSide()) {
                    net.minecraft.world.Containers.dropItemStack(
                            this.level,
                            this.worldPosition.getX() + 0.5,
                            this.worldPosition.getY() + 0.5,
                            this.worldPosition.getZ() + 0.5,
                            leftover
                    );
                }
            }
            remaining -= chunk;
        }
    }

    private void finishPlan() {
        this.progress = 0;
        this.pendingBatchCount = 0;
        this.myPlan = null;
        this.myPattern = ItemStack.EMPTY;
        this.pushDirection = null;
        ejectRemainders();
        this.saveChanges();
    }

    private void pushOut(ItemStack output) {
        if (this.pushDirection == null) {
            for (Direction d : Direction.values()) {
                output = pushTo(output, d);
            }
        } else {
            output = pushTo(output, this.pushDirection);
        }

        this.gridInv.setItemDirect(OUTPUT_SLOT, output);
    }

    private void ejectRemainders() {
        for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
            ItemStack stack = this.gridInv.getStackInSlot(i);
            if (!stack.isEmpty()) {
                ItemStack remaining = (this.pushDirection != null) ? pushTo(stack, this.pushDirection) : stack;
                if (!remaining.isEmpty()) {
                    for (Direction d : Direction.values()) {
                        remaining = pushTo(remaining, d);
                        if (remaining.isEmpty()) {
                            break;
                        }
                    }
                }
                this.gridInv.setItemDirect(i, remaining);
            }
        }
    }

    private ItemStack pushTo(ItemStack output, Direction d) {
        if (output.isEmpty() || this.level == null) {
            return output;
        }

        BlockEntity te = this.level.getBlockEntity(this.worldPosition.relative(d));
        if (te == null) {
            return output;
        }

        var adaptor = InternalInventory.wrapExternal(te, d.getOpposite());
        if (adaptor == null) {
            return output;
        }

        int size = output.getCount();
        output = adaptor.addItems(output);
        if (output.getCount() != size) {
            this.saveChanges();
        }

        return output;
    }

    public int getCraftingProgress() {
        return (int) Math.min(100, Math.max(0, this.progress));
    }

    @Override
    public void onReady() {
        super.onReady();
        if (!this.myPattern.isEmpty() && this.level != null) {
            if (PatternDetailsHelper.decodePattern(this.myPattern, this.level) instanceof ExtremePatternDetails details) {
                this.myPlan = details;
                wakeUp();
            } else {
                this.myPattern = ItemStack.EMPTY;
                this.pushDirection = null;
                this.progress = 0;
                for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
                    this.gridInv.setItemDirect(i, ItemStack.EMPTY);
                }
                this.saveChanges();
            }
        }
    }

    @Override
    public void saveAdditional(CompoundTag data) {
        super.saveAdditional(data);
        if (!this.myPattern.isEmpty()) {
            data.put("myPlan", this.myPattern.save(new CompoundTag()));
            if (this.pushDirection != null) {
                data.putInt("pushDirection", this.pushDirection.ordinal());
            }

            data.putInt("batchCount", Math.max(1, this.pendingBatchCount));
        }

        data.putDouble("progress", this.progress);
        this.upgrades.writeToNBT(data, "upgrades");
    }

    @Override
    public void loadTag(CompoundTag data) {
        super.loadTag(data);
        if (data.contains("myPlan")) {
            this.myPattern = ItemStack.of(data.getCompound("myPlan"));
            if (data.contains("pushDirection")) {
                int dirIdx = data.getInt("pushDirection");
                if (dirIdx >= 0 && dirIdx < Direction.values().length) {
                    this.pushDirection = Direction.values()[dirIdx];
                }
            }
            this.pendingBatchCount = data.contains("batchCount") ? Math.max(1, data.getInt("batchCount")) : 1;
        } else {
            this.pendingBatchCount = 0;
        }

        this.progress = data.getDouble("progress");
        this.upgrades.readFromNBT(data, "upgrades");
    }

    @Override
    protected void writeToStream(FriendlyByteBuf data) {
        super.writeToStream(data);
        data.writeBoolean(this.isPowered);
    }

    @Override
    protected boolean readFromStream(FriendlyByteBuf data) {
        boolean ret = super.readFromStream(data);
        boolean powered = data.readBoolean();
        ret = powered != this.isPowered || ret;
        this.isPowered = powered;
        return ret;
    }

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        if (reason != IGridNodeListener.State.GRID_BOOT) {
            boolean newState = false;
            var grid = getMainNode().getGrid();
            if (grid != null) {
                newState = this.getMainNode().isPowered()
                        && grid.getEnergyService().extractAEPower(1, Actionable.SIMULATE, PowerMultiplier.CONFIG) > 0.0001;
            }

            if (newState != this.isPowered) {
                this.isPowered = newState;
                this.markForUpdate();
            }
        }
    }

    @Override
    public boolean isPowered() {
        return this.isPowered;
    }

    @Override
    public boolean isActive() {
        return this.isPowered;
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.COVERED;
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return this.upgrades;
    }

    @Override
    public InternalInventory getInternalInventory() {
        return this.gridInv;
    }

    @Override
    public void onChangeInventory(InternalInventory inv, int slot) {
        saveChanges();
    }

    @Override
    protected InternalInventory getExposedInventoryForSide(Direction side) {
        return this.gridInvExt;
    }

    @Override
    public @Nullable InternalInventory getSubInventory(ResourceLocation id) {
        if (id.equals(ISegmentedInventory.UPGRADES)) {
            return this.upgrades;
        }
        return super.getSubInventory(id);
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        for (ItemStack upgrade : this.upgrades) {
            if (!upgrade.isEmpty()) {
                drops.add(upgrade);
            }
        }
    }

    @Override
    public void clearContent() {
        super.clearContent();
        this.upgrades.clear();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction facing) {
        if (Capabilities.CRAFTING_MACHINE == capability) {
            return Capabilities.CRAFTING_MACHINE.orEmpty(capability, LazyOptional.of(() -> this));
        }
        return super.getCapability(capability, facing);
    }

    private static class OutputExtractFilter implements IAEItemFilter {
        @Override
        public boolean allowExtract(InternalInventory inv, int slot, int amount) {
            return slot == OUTPUT_SLOT;
        }

        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return false;
        }
    }
}
