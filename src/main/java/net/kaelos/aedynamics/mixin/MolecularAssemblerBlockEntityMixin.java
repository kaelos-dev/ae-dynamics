package net.kaelos.aedynamics.mixin;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.stacks.KeyCounter;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.blockentity.crafting.IMolecularAssemblerSupportedPattern;
import appeng.blockentity.crafting.MolecularAssemblerBlockEntity;
import appeng.blockentity.grid.AENetworkedInvBlockEntity;
import appeng.util.inv.AppEngInternalInventory;
import net.kaelos.aedynamics.config.ModConfig;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;
import java.util.List;

@Mixin(value = MolecularAssemblerBlockEntity.class, remap = false)
public abstract class MolecularAssemblerBlockEntityMixin extends AENetworkedInvBlockEntity {
    @Unique
    private static final double COMPLETE_PROGRESS = 100.0;
    @Unique
    private static final int GRID_SLOTS = 9;
    @Unique
    private static final int OUTPUT_SLOT = 9;
    @Unique
    private static final String NBT_BATCH_COUNT = "aedynamics_batch_count";

    @Shadow @Final private AppEngInternalInventory gridInv;
    @Shadow private IUpgradeInventory upgrades;
    @Shadow private Direction pushDirection;
    @Shadow private IMolecularAssemblerSupportedPattern myPlan;
    @Shadow private boolean forcePlan;
    @Shadow private double progress;

    @Shadow protected abstract ItemStack pushTo(ItemStack output, Direction d);

    @Unique
    private int aedynamics$batchCount = 0;

    public MolecularAssemblerBlockEntityMixin(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
        super(blockEntityType, pos, blockState);
    }

    @Inject(method = "pushPattern", at = @At("HEAD"), cancellable = true)
    private void onPushPatternHead(
            IPatternDetails patternDetails,
            KeyCounter[] table,
            Direction where,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (this.upgrades == null || this.upgrades.getInstalledUpgrades(ModItems.MOLECULAR_STACK_CARD.get()) <= 0) {
            return;
        }

        if (!this.forcePlan || this.myPlan == null || this.pushDirection != where) {
            return;
        }

        if (!this.gridInv.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
            return;
        }

        if (!(patternDetails instanceof IMolecularAssemblerSupportedPattern supportedPattern)) {
            return;
        }

        if (!this.myPlan.equals(supportedPattern)) {
            return;
        }

        int currentBatch = Math.max(1, this.aedynamics$batchCount);
        int maxBatch = aedynamics$getMaxBatchForPlan(supportedPattern);
        if (currentBatch >= maxBatch) {
            return;
        }

        if (!aedynamics$matchesCurrentGrid(supportedPattern, table)) {
            return;
        }

        // Consume inputs from the pattern table without overwriting gridInv
        supportedPattern.fillCraftingGrid(table, (slot, stack) -> {});
        this.aedynamics$batchCount = currentBatch + 1;
        this.saveChanges();
        cir.setReturnValue(true);
    }

    @Inject(method = "pushPattern", at = @At("RETURN"))
    private void onPushPatternReturn(
            IPatternDetails patternDetails,
            KeyCounter[] table,
            Direction where,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (Boolean.TRUE.equals(cir.getReturnValue()) && this.aedynamics$batchCount <= 0) {
            this.aedynamics$batchCount = 1;
        }
    }

    @Inject(method = "tickingRequest", at = @At("HEAD"))
    private void applyQuantumSpeed(IGridNode node, int ticksSinceLastCall, CallbackInfoReturnable<TickRateModulation> cir) {
        if (this.myPlan == null || !this.gridInv.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
            return;
        }

        if (this.progress >= COMPLETE_PROGRESS || this.upgrades == null || !this.getMainNode().isActive()) {
            return;
        }

        if (this.upgrades.getInstalledUpgrades(ModItems.QUANTUM_SPEED_CARD.get()) <= 0) {
            return;
        }

        var grid = this.getMainNode().getGrid();
        if (grid == null) {
            return;
        }

        int batch = Math.max(1, this.aedynamics$batchCount);
        double basePower = ModConfig.ASSEMBLER_QUANTUM_SPEED_POWER.get();
        double requiredPower = basePower + (batch - 1) * (basePower * 0.25);

        if (requiredPower <= 0) {
            this.progress = COMPLETE_PROGRESS;
        } else {
            double remainingFraction = Math.max(0.0, (COMPLETE_PROGRESS - this.progress) / COMPLETE_PROGRESS);
            double neededNow = Math.max(1.0, requiredPower * remainingFraction);
            double extracted = grid.getEnergyService().extractAEPower(neededNow, Actionable.MODULATE, PowerMultiplier.CONFIG);
            if (extracted >= neededNow - 0.01) {
                this.progress = COMPLETE_PROGRESS;
            } else if (extracted > 0) {
                this.progress += (extracted / requiredPower) * COMPLETE_PROGRESS;
            }
        }
    }

    @Inject(method = "pushOut", at = @At("HEAD"))
    private void onPushOut(ItemStack output, CallbackInfo ci) {
        int extraCrafts = this.aedynamics$batchCount - 1;
        this.aedynamics$batchCount = 0;

        if (extraCrafts <= 0 || output.isEmpty()) {
            return;
        }

        int totalExtraItems = extraCrafts * output.getCount();
        int maxStackSize = Math.max(1, output.getMaxStackSize());

        while (totalExtraItems > 0) {
            int chunk = Math.min(totalExtraItems, maxStackSize);
            ItemStack stack = output.copy();
            stack.setCount(chunk);
            ItemStack remaining = aedynamics$pushBatchOutput(stack);
            if (!remaining.isEmpty()) {
                // Target refused further items; drop remaining chunk and continue draining so nothing is lost
                if (this.level != null && !this.level.isClientSide()) {
                    net.minecraft.world.Containers.dropItemStack(
                            this.level,
                            this.worldPosition.getX() + 0.5,
                            this.worldPosition.getY() + 0.5,
                            this.worldPosition.getZ() + 0.5,
                            remaining
                    );
                }
            }
            totalExtraItems -= chunk;
        }
    }

    @Unique
    private int aedynamics$getMaxBatchForPlan(IMolecularAssemblerSupportedPattern pattern) {
        int configMax = ModConfig.ASSEMBLER_MOLECULAR_STACK_MAX_BATCH.get();
        var outputs = pattern.getOutputs();
        if (!outputs.isEmpty() && outputs.getFirst().what() instanceof appeng.api.stacks.AEItemKey outKey) {
            int maxStack = Math.max(1, outKey.getMaxStackSize());
            int perCraft = (int) Math.max(1, outputs.getFirst().amount());
            int craftsPerStack = Math.max(1, maxStack / perCraft);
            return Math.min(configMax, craftsPerStack * 8);
        }
        return configMax;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void onSaveAdditional(CompoundTag data, HolderLookup.Provider registries, CallbackInfo ci) {
        if (this.aedynamics$batchCount > 1) {
            data.putInt(NBT_BATCH_COUNT, this.aedynamics$batchCount);
        }
    }

    @Inject(method = "loadTag", at = @At("TAIL"))
    private void onLoadTag(CompoundTag data, HolderLookup.Provider registries, CallbackInfo ci) {
        this.aedynamics$batchCount = data.contains(NBT_BATCH_COUNT) ? Math.max(0, data.getInt(NBT_BATCH_COUNT)) : 0;
    }

    @Inject(method = "addAdditionalDrops", at = @At("TAIL"))
    private void onAddAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops, CallbackInfo ci) {
        int extraBatches = this.aedynamics$batchCount - 1;
        if (extraBatches <= 0) {
            return;
        }

        for (int slot = 0; slot < GRID_SLOTS; slot++) {
            ItemStack stack = this.gridInv.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }

            int remaining = extraBatches * stack.getCount();
            int maxStackSize = Math.max(1, stack.getMaxStackSize());
            while (remaining > 0) {
                int chunk = Math.min(remaining, maxStackSize);
                ItemStack drop = stack.copy();
                drop.setCount(chunk);
                drops.add(drop);
                remaining -= chunk;
            }
        }
    }

    @Unique
    private boolean aedynamics$matchesCurrentGrid(IMolecularAssemblerSupportedPattern pattern, KeyCounter[] table) {
        KeyCounter[] probe = new KeyCounter[table.length];
        for (int i = 0; i < table.length; i++) {
            probe[i] = new KeyCounter();
            probe[i].addAll(table[i]);
        }

        ItemStack[] expected = new ItemStack[GRID_SLOTS];
        Arrays.fill(expected, ItemStack.EMPTY);
        pattern.fillCraftingGrid(probe, (slot, stack) -> {
            if (slot >= 0 && slot < GRID_SLOTS) {
                expected[slot] = stack;
            }
        });

        for (int i = 0; i < GRID_SLOTS; i++) {
            ItemStack current = this.gridInv.getStackInSlot(i);
            ItemStack incoming = expected[i];
            if (current.isEmpty() != incoming.isEmpty()) {
                return false;
            }

            if (!current.isEmpty() && (incoming.hasCraftingRemainingItem()
                    || !ItemStack.isSameItemSameComponents(current, incoming)
                    || current.getCount() != incoming.getCount())) {
                return false;
            }
        }

        return true;
    }

    @Unique
    private ItemStack aedynamics$pushBatchOutput(ItemStack stack) {
        if (this.pushDirection != null) {
            return this.pushTo(stack, this.pushDirection);
        }

        ItemStack remaining = stack;
        for (Direction d : Direction.values()) {
            remaining = this.pushTo(remaining, d);
            if (remaining.isEmpty()) {
                break;
            }
        }

        return remaining;
    }
}
