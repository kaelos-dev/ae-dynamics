package net.kaelos.aedynamics.mixin;

import appeng.me.cluster.implementations.CraftingCPUCluster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = CraftingCPUCluster.class, remap = false)
public abstract class CraftingCPUClusterMixin {
    @ModifyConstant(
            method = "addBlockEntity",
            constant = @Constant(intValue = 16)
    )
    private int allowHighThreadAccelerators(int originalLimit) {
        return Integer.MAX_VALUE;
    }
}
