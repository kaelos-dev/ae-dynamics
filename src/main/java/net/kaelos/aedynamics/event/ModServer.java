package net.kaelos.aedynamics.event;

import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEParts;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@SuppressWarnings("unused")
@Mod.EventBusSubscriber(modid = AED.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModServer {
    @SubscribeEvent
    public static void onCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Upgrades.add(ModItems.MOLECULAR_STACK_CARD.get(), AEBlocks.INSCRIBER, 1);
            Upgrades.add(ModItems.MOLECULAR_STACK_CARD.get(), AEParts.EXPORT_BUS, 1);
            Upgrades.add(ModItems.MOLECULAR_STACK_CARD.get(), AEParts.IMPORT_BUS, 1);

            Upgrades.add(ModItems.ADVANCED_SPEED_CARD.get(), AEBlocks.IO_PORT, 1);
            Upgrades.add(ModItems.ADVANCED_SPEED_CARD.get(), AEParts.IMPORT_BUS, 1);
            Upgrades.add(ModItems.ADVANCED_SPEED_CARD.get(), AEParts.EXPORT_BUS, 1);
            Upgrades.add(ModItems.ADVANCED_SPEED_CARD.get(), AEBlocks.INSCRIBER, 1);
            Upgrades.add(ModItems.ADVANCED_SPEED_CARD.get(), AEBlocks.MOLECULAR_ASSEMBLER, 1);

            String patternProviderGroup = "block." + AED.MOD_ID + ".advanced_pattern_provider";
            Upgrades.add(ModItems.EXPANSION_CARD.get(), ModBlocks.ADVANCED_PATTERN_PROVIDER.get(), 2, patternProviderGroup);
            Upgrades.add(ModItems.EXPANSION_CARD.get(), ModItems.ADVANCED_PATTERN_PROVIDER.get(), 2, patternProviderGroup);
        });
    }
}
