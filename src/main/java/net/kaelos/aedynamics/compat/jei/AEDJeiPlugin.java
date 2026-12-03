package net.kaelos.aedynamics.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.kaelos.aedynamics.AED;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("unused")
@JeiPlugin
public class AEDJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_UID =
            ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "jei_plugin");
    private static final ResourceLocation EXTREME_CRAFT_UID =
            ResourceLocation.fromNamespaceAndPath("avaritia", "extreme_craft");

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.getJeiHelpers()
                .getAllRecipeTypes()
                .filter(type -> type.getUid().equals(EXTREME_CRAFT_UID))
                .findFirst()
                .ifPresent(type -> registerExtremeTransfer(registration, type));
    }

    private <R> void registerExtremeTransfer(IRecipeTransferRegistration registration, RecipeType<R> recipeType) {
        registration.addRecipeTransferHandler(new ExtremePatternTransferHandler<>(recipeType), recipeType);
    }
}
