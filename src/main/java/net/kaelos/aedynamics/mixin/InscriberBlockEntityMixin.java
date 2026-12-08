package net.kaelos.aedynamics.mixin;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.IGridNode;
import appeng.api.networking.energy.IEnergyService;
import appeng.api.networking.energy.IEnergySource;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.blockentity.grid.AENetworkedPoweredBlockEntity;
import appeng.blockentity.misc.InscriberBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipe;
import appeng.util.inv.AppEngInternalInventory;
import net.kaelos.aedynamics.config.ModConfig;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {InscriberBlockEntity.class}, remap = false)
public abstract class InscriberBlockEntityMixin extends AENetworkedPoweredBlockEntity {
    @Shadow @Final private AppEngInternalInventory topItemHandler;
    @Shadow @Final private AppEngInternalInventory bottomItemHandler;
    @Shadow @Final private AppEngInternalInventory sideItemHandler;
    @Shadow private int finalStep;
    @Shadow private int processingTime;

    @Shadow public abstract boolean isSmash();
    @Shadow public abstract void setSmash(boolean smash);
    @Shadow public abstract InscriberRecipe getTask();
    @Shadow public abstract int getMaxProcessingTime();
    @Shadow public abstract IUpgradeInventory getUpgrades();
    @Shadow protected abstract boolean hasCraftWork();
    @Shadow protected abstract boolean pushOutResult();
    @Shadow protected abstract boolean hasAutoExportWork();

    public InscriberBlockEntityMixin(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState state) {
        super(blockEntityType, pos, state);
    }

    @Inject(
            method = "tickingRequest",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onTickingRequest(IGridNode node, int ticksSinceLastCall, CallbackInfoReturnable<TickRateModulation> cir) {
        boolean hasStack = this.getUpgrades().getInstalledUpgrades(ModItems.MOLECULAR_STACK_CARD.get()) > 0;
        boolean hasQuantum = this.getUpgrades().getInstalledUpgrades(ModItems.QUANTUM_SPEED_CARD.get()) > 0;

        if (!hasStack && !hasQuantum) {
            return;
        }

        int maxBatchSize = hasStack ? ModConfig.INSCRIBER_MOLECULAR_STACK_MAX_BATCH.get() : 1;

        if (this.isSmash()) {
            if (hasQuantum) {
                this.finalStep = (this.finalStep < 8) ? 8 : 16;
            } else {
                this.finalStep++;
            }

            if (this.finalStep == 8) {
                final InscriberRecipe out = this.getTask();
                if (out != null) {
                    int batchSize = aedynamics$calculateBatchSize(out, maxBatchSize);

                    if (batchSize > 0) {
                        ItemStack outputStack = out.getResultItem().copy();
                        outputStack.setCount(batchSize * out.getResultItem().getCount());

                        if (this.sideItemHandler.insertItem(1, outputStack, false).isEmpty()) {
                            this.processingTime = 0;

                            if (out.getProcessType() == InscriberProcessType.PRESS) {
                                if (!out.getTopOptional().isEmpty()) {
                                    this.topItemHandler.extractItem(0, batchSize, false);
                                }
                                if (!out.getBottomOptional().isEmpty()) {
                                    this.bottomItemHandler.extractItem(0, batchSize, false);
                                }
                            }

                            this.sideItemHandler.extractItem(0, batchSize, false);
                        }
                    }
                }

                this.saveChanges();
            } else if (this.finalStep >= 16) {
                this.finalStep = 0;
                this.setSmash(false);
                this.markForUpdate();
            }
        } else if (this.hasCraftWork()) {
            getMainNode().ifPresent(iGrid -> {
                IEnergyService service = iGrid.getEnergyService();
                IEnergySource source = this;

                final InscriberRecipe currentTask = this.getTask();
                final int batchSize = (currentTask != null)
                        ? Math.max(1, aedynamics$calculateBatchSize(currentTask, maxBatchSize))
                        : 1;

                final int speedFactor;
                final double basePower;
                if (hasQuantum) {
                    speedFactor = this.getMaxProcessingTime();
                    basePower = ModConfig.INSCRIBER_QUANTUM_SPEED_POWER.get();
                } else {
                    speedFactor = switch (this.getUpgrades().getInstalledUpgrades(AEItems.SPEED_CARD)) {
                        case 1 -> 3;
                        case 2 -> 5;
                        case 3 -> 10;
                        case 4 -> 50;
                        default -> 2;
                    };
                    basePower = 10.0 * speedFactor;
                }

                final double powerConsumption = basePower + (batchSize - 1) * (basePower * 0.25);
                final double powerThreshold = powerConsumption - 0.01;
                double powerReq = this.extractAEPower(powerConsumption, Actionable.SIMULATE, PowerMultiplier.CONFIG);

                if (powerReq <= powerThreshold) {
                    source = service;
                    powerReq = service.extractAEPower(powerConsumption, Actionable.SIMULATE, PowerMultiplier.CONFIG);
                }

                if (powerReq > powerThreshold) {
                    source.extractAEPower(powerConsumption, Actionable.MODULATE, PowerMultiplier.CONFIG);
                    this.processingTime += speedFactor;
                } else if (powerReq > 0.01 && powerConsumption > 0) {
                    double extracted = source.extractAEPower(powerReq, Actionable.MODULATE, PowerMultiplier.CONFIG);
                    if (extracted > 0) {
                        int scaledProgress = Math.max(1, (int) Math.floor(speedFactor * (extracted / powerConsumption)));
                        this.processingTime += scaledProgress;
                    }
                }
            });

            if (this.processingTime >= this.getMaxProcessingTime()) {
                this.processingTime = this.getMaxProcessingTime();

                final InscriberRecipe out = this.getTask();
                if (out != null) {
                    int batchSize = aedynamics$calculateBatchSize(out, maxBatchSize);

                    if (batchSize > 0) {
                        ItemStack testOutput = out.getResultItem().copy();
                        testOutput.setCount(batchSize * out.getResultItem().getCount());

                        if (this.sideItemHandler.insertItem(1, testOutput, true).isEmpty()) {
                            this.setSmash(true);
                            this.finalStep = 0;
                            this.markForUpdate();
                        }
                    }
                }
            }
        }

        TickRateModulation modulation;
        if (this.pushOutResult()) {
            modulation = TickRateModulation.URGENT;
        } else {
            modulation = this.hasCraftWork() ? TickRateModulation.URGENT
                    : this.hasAutoExportWork() ? TickRateModulation.SLOWER : TickRateModulation.SLEEP;
        }

        cir.setReturnValue(modulation);
    }

    @Unique
    private int aedynamics$calculateBatchSize(InscriberRecipe recipe, int maxBatchSize) {
        ItemStack resultTemplate = recipe.getResultItem();
        int perCraft = resultTemplate.getCount();
        if (resultTemplate.isEmpty() || perCraft <= 0) {
            return 0;
        }

        int batch = maxBatchSize;

        ItemStack middleStack = this.sideItemHandler.getStackInSlot(0);
        if (middleStack.isEmpty()) {
            return 0;
        }
        batch = Math.min(batch, middleStack.getCount());

        if (recipe.getProcessType() == InscriberProcessType.PRESS) {
            if (!recipe.getTopOptional().isEmpty()) {
                ItemStack topStack = this.topItemHandler.getStackInSlot(0);
                if (topStack.isEmpty()) {
                    return 0;
                }
                batch = Math.min(batch, topStack.getCount());
            }

            if (!recipe.getBottomOptional().isEmpty()) {
                ItemStack bottomStack = this.bottomItemHandler.getStackInSlot(0);
                if (bottomStack.isEmpty()) {
                    return 0;
                }
                batch = Math.min(batch, bottomStack.getCount());
            }
        }

        int maxStackSize = Math.min(resultTemplate.getMaxStackSize(), this.sideItemHandler.getSlotLimit(1));
        ItemStack outputSlot = this.sideItemHandler.getStackInSlot(1);
        if (outputSlot.isEmpty()) {
            batch = Math.min(batch, maxStackSize / perCraft);
        } else {
            if (!ItemStack.isSameItemSameComponents(outputSlot, resultTemplate)) {
                return 0;
            }
            int spaceLeft = maxStackSize - outputSlot.getCount();
            batch = Math.min(batch, spaceLeft / perCraft);
        }

        return Math.max(batch, 0);
    }
}
