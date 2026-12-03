package net.kaelos.aedynamics;

import net.kaelos.aedynamics.config.ModConfig;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.definitions.ModBlockEntities;
import net.kaelos.aedynamics.definitions.ModCreativeModeTabs;
import net.kaelos.aedynamics.definitions.ModItems;
import net.kaelos.aedynamics.definitions.ModMenus;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

@Mod(AED.MOD_ID)
public class AED {
    public static final String MOD_ID = "aedynamics";

    public AED(final FMLJavaModLoadingContext context) {
        context.registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON, ModConfig.SPEC);

        IEventBus eventBus = context.getModEventBus();

        ModItems.register(eventBus);
        ModCreativeModeTabs.register(eventBus);
        ModBlocks.register(eventBus);
        ModBlockEntities.register(eventBus);

        eventBus.addListener((RegisterEvent event) -> {
            if (event.getRegistryKey().equals(ForgeRegistries.Keys.MENU_TYPES)) {
                ModMenus.init(event);
            }
        });
    }
}
