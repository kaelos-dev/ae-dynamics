package net.kaelos.aedynamics.mixin.client;

import appeng.client.gui.style.StyleManager;
import appeng.core.AppEng;
import net.kaelos.aedynamics.AED;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = StyleManager.class, remap = false)
public abstract class StyleManagerMixin {
    @Shadow
    private static ResourceManager resourceManager;

    @Redirect(
            method = "loadMergedJsonTree",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/core/AppEng;makeId(Ljava/lang/String;)Lnet/minecraft/resources/Identifier;"
            )
    )
    private static Identifier resolveModScreenStyle(String path) {
        Identifier ae2Id = AppEng.makeId(path);
        if (resourceManager != null && resourceManager.getResource(ae2Id).isPresent()) {
            return ae2Id;
        }

        Identifier modId = Identifier.fromNamespaceAndPath(AED.MOD_ID, path);
        if (resourceManager != null && resourceManager.getResource(modId).isPresent()) {
            return modId;
        }

        return ae2Id;
    }
}
