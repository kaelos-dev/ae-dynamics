package net.kaelos.aedynamics.mixin;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.blockentity.crafting.MolecularAssemblerBlockEntity;
import appeng.blockentity.grid.AENetworkInvBlockEntity;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MolecularAssemblerBlockEntity.class, remap = false)
public abstract class MolecularAssemblerBlockEntityMixin extends AENetworkInvBlockEntity {
    @Unique
    private static final double COMPLETE_PROGRESS = 100.0;
    @Unique
    private static final double MIN_POWER_CHECK = 10.0;

    @Shadow private IUpgradeInventory upgrades;
    @Shadow private double progress;

    public MolecularAssemblerBlockEntityMixin(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
        super(blockEntityType, pos, blockState);
    }

    @Inject(
            method = "tickingRequest",
            at = @At("HEAD")
    )
    private void applyAdvancedSpeed(IGridNode node, int ticksSinceLastCall, CallbackInfoReturnable<TickRateModulation> cir) {
        if (this.progress >= COMPLETE_PROGRESS || this.upgrades == null) {
            return;
        }

        if (this.upgrades.getInstalledUpgrades(ModItems.ADVANCED_SPEED_CARD.get()) > 0 && this.getMainNode().isActive()) {
            var grid = this.getMainNode().getGrid();
            if (grid != null && grid.getEnergyService().extractAEPower(MIN_POWER_CHECK, Actionable.SIMULATE, PowerMultiplier.CONFIG) > 0) {
                this.progress = COMPLETE_PROGRESS;
            }
        }
    }
}
