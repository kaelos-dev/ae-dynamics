package net.kaelos.aedynamics;

import appeng.api.AECapabilities;
import appeng.api.parts.RegisterPartCapabilitiesEvent;
import net.kaelos.aedynamics.config.ModConfig;
import net.kaelos.aedynamics.definitions.*;
import net.kaelos.aedynamics.entity.part.provider.AdvancedPatternProviderPart;
import net.kaelos.aedynamics.network.ModNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@SuppressWarnings("unused")
@Mod(AED.MOD_ID)
public class AED {
    public static final String MOD_ID = "aedynamics";

    public AED(final IEventBus eventBus, final ModContainer modContainer) {
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, ModConfig.SPEC);

        ModDataComponents.register(eventBus);
        ModBlockEntities.register(eventBus);
        ModBlocks.register(eventBus);
        ModCreativeModeTabs.register(eventBus);
        ModItems.register(eventBus);
        ModMenus.register(eventBus);

        eventBus.addListener(ModNetwork::register);
        eventBus.addListener(this::registerCapabilities);
        eventBus.addListener(this::registerPartCapabilities);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Grid node host capability for all networked block entities
        event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST,
                ModBlockEntities.ADVANCED_CRAFTING_UNITS.get(),
                (be, unused) -> be
        );
        event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST,
                ModBlockEntities.ADVANCED_CRAFTING_MONITOR.get(),
                (be, unused) -> be
        );
        event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST,
                ModBlockEntities.ADVANCED_PATTERN_PROVIDER_BE.get(),
                (be, unused) -> be
        );
        event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST,
                ModBlockEntities.EXTREME_MOLECULAR_ASSEMBLER_BE.get(),
                (be, unused) -> be
        );

        // Extreme Molecular Assembler crafting machine & item handler
        event.registerBlockEntity(
                AECapabilities.CRAFTING_MACHINE,
                ModBlockEntities.EXTREME_MOLECULAR_ASSEMBLER_BE.get(),
                (be, side) -> be
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.EXTREME_MOLECULAR_ASSEMBLER_BE.get(),
                (be, side) -> be.getExposedItemHandler(side)
        );

        // Advanced Pattern Provider return inventory (AE2 automatically adapts ItemHandler/FluidHandler from this)
        event.registerBlockEntity(
                AECapabilities.GENERIC_INTERNAL_INV,
                ModBlockEntities.ADVANCED_PATTERN_PROVIDER_BE.get(),
                (be, side) -> be.getLogic().getReturnInv()
        );
    }

    private void registerPartCapabilities(RegisterPartCapabilitiesEvent event) {
        event.register(
                AECapabilities.GENERIC_INTERNAL_INV,
                (part, side) -> part.getLogic().getReturnInv(),
                AdvancedPatternProviderPart.class
        );
    }
}
