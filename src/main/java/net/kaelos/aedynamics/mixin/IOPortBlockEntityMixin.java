package net.kaelos.aedynamics.mixin;

import appeng.api.upgrades.IUpgradeInventory;
import appeng.blockentity.storage.IOPortBlockEntity;
import net.kaelos.aedynamics.config.ModConfig;
import net.kaelos.aedynamics.definitions.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = IOPortBlockEntity.class, remap = false)
public abstract class IOPortBlockEntityMixin {
    @Shadow
    public abstract IUpgradeInventory getUpgrades();

    @ModifyVariable(method = "tickingRequest", at = @At(value = "STORE", ordinal = 0))
    private long modifyItemsToMove(long originalItemsToMove) {
        IUpgradeInventory upgrades = this.getUpgrades();
        boolean hasStack = upgrades.getInstalledUpgrades(ModItems.MOLECULAR_STACK_CARD.get()) > 0;
        boolean hasQuantum = upgrades.getInstalledUpgrades(ModItems.QUANTUM_SPEED_CARD.get()) > 0;

        if (hasStack && hasQuantum) {
            return ModConfig.IO_PORT_COMBINED_ITEMS.get();
        }

        if (hasStack) {
            return ModConfig.IO_PORT_MOLECULAR_STACK_ITEMS.get();
        }

        if (hasQuantum) {
            return ModConfig.IO_PORT_QUANTUM_SPEED_ITEMS.get();
        }

        return originalItemsToMove;
    }
}
