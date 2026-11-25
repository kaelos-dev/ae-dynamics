package net.kaelos.aedynamics.definitions;

import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.menu.AdvancedPatternProviderMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

public final class ModMenus {
    public static void init(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.MENU_TYPES, helper -> helper.register(
                ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "advanced_pattern_provider"),
                AdvancedPatternProviderMenu.TYPE
        ));
    }
}
