package net.kaelos.aedynamics.mixin;

import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.parts.automation.IOBusPart;
import net.kaelos.aedynamics.config.ModConfig;
import net.kaelos.aedynamics.definitions.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = IOBusPart.class, remap = false)
public abstract class IOBusPartMixin {
    @Inject(method = "getOperationsPerTick", at = @At("HEAD"), cancellable = true)
    private void onGetOperationsPerTick(CallbackInfoReturnable<Integer> cir) {
        IUpgradeInventory upgrades = ((IUpgradeableObject) this).getUpgrades();
        boolean hasStack = upgrades.getInstalledUpgrades(ModItems.MOLECULAR_STACK_CARD.get()) > 0;
        boolean hasQuantum = upgrades.getInstalledUpgrades(ModItems.QUANTUM_SPEED_CARD.get()) > 0;

        if (hasStack && hasQuantum) {
            cir.setReturnValue(ModConfig.COMBINED_BUS_OPERATIONS.get());
        } else if (hasStack) {
            cir.setReturnValue(ModConfig.MOLECULAR_STACK_BUS_OPERATIONS.get());
        } else if (hasQuantum) {
            cir.setReturnValue(ModConfig.QUANTUM_SPEED_BUS_OPERATIONS.get());
        }
    }
}
