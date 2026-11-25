package net.kaelos.aedynamics.mixin;

import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.parts.automation.IOBusPart;
import net.kaelos.aedynamics.definitions.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = IOBusPart.class, remap = false)
public abstract class IOBusPartMixin {
    @Unique
    private static final int STACK_CARD_OPERATIONS = 50_000;
    @Unique
    private static final int ADVANCED_SPEED_OPERATIONS = 1024;

    @Inject(
            method = "getOperationsPerTick",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onGetOperationsPerTick(CallbackInfoReturnable<Integer> cir) {
        IUpgradeInventory upgrades = ((IUpgradeableObject) this).getUpgrades();

        if (upgrades.getInstalledUpgrades(ModItems.MOLECULAR_STACK_CARD.get()) > 0) {
            cir.setReturnValue(STACK_CARD_OPERATIONS);
            return;
        }

        if (upgrades.getInstalledUpgrades(ModItems.ADVANCED_SPEED_CARD.get()) > 0) {
            cir.setReturnValue(ADVANCED_SPEED_OPERATIONS);
        }
    }
}
