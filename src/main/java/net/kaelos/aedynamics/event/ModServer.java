package net.kaelos.aedynamics.event;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.crafting.pattern.ExtremePatternDecoder;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.definitions.ModItems;
import net.kaelos.aedynamics.network.ModNetwork;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@SuppressWarnings("unused")
@Mod.EventBusSubscriber(modid = AED.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModServer {
    @SubscribeEvent
    public static void onCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModNetwork.register();
            PatternDetailsHelper.registerDecoder(ExtremePatternDecoder.INSTANCE);

            // Molecular Stack Card — batching / high-volume operations
            Upgrades.add(ModItems.MOLECULAR_STACK_CARD.get(), AEBlocks.INSCRIBER, 1);
            Upgrades.add(ModItems.MOLECULAR_STACK_CARD.get(), AEBlocks.IO_PORT, 1);
            Upgrades.add(ModItems.MOLECULAR_STACK_CARD.get(), AEParts.IMPORT_BUS, 1);
            Upgrades.add(ModItems.MOLECULAR_STACK_CARD.get(), AEParts.EXPORT_BUS, 1);
            Upgrades.add(ModItems.MOLECULAR_STACK_CARD.get(), AEBlocks.MOLECULAR_ASSEMBLER, 1);
            Upgrades.add(ModItems.MOLECULAR_STACK_CARD.get(), ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get(), 1);

            // Quantum Acceleration Card — instant/high-frequency processing
            Upgrades.add(ModItems.QUANTUM_SPEED_CARD.get(), AEBlocks.INSCRIBER, 1);
            Upgrades.add(ModItems.QUANTUM_SPEED_CARD.get(), AEBlocks.IO_PORT, 1);
            Upgrades.add(ModItems.QUANTUM_SPEED_CARD.get(), AEParts.IMPORT_BUS, 1);
            Upgrades.add(ModItems.QUANTUM_SPEED_CARD.get(), AEParts.EXPORT_BUS, 1);
            Upgrades.add(ModItems.QUANTUM_SPEED_CARD.get(), AEBlocks.MOLECULAR_ASSEMBLER, 1);
            Upgrades.add(ModItems.QUANTUM_SPEED_CARD.get(), ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get(), 1);

            // Expansion Card — extra pattern rows in Advanced Pattern Provider only
            String patternProviderGroup = "block." + AED.MOD_ID + ".advanced_pattern_provider";
            Upgrades.add(ModItems.EXPANSION_CARD.get(), ModBlocks.ADVANCED_PATTERN_PROVIDER.get(), 2, patternProviderGroup);
            Upgrades.add(ModItems.EXPANSION_CARD.get(), ModItems.ADVANCED_PATTERN_PROVIDER.get(), 2, patternProviderGroup);

            // Standard AE2 speed cards in Extreme Molecular Assembler
            Upgrades.add(AEItems.SPEED_CARD, ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get(), 5);
        });
    }
}
