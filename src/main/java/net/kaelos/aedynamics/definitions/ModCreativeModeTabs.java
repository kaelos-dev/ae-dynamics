package net.kaelos.aedynamics.definitions;

import net.kaelos.aedynamics.AED;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AED.MOD_ID);

    @SuppressWarnings("unused")
    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + AED.MOD_ID + ".main"))
                    .icon(() -> new ItemStack(ModItems.ADVANCED_ITEM_CELL_HOUSING.get()))
                    .displayItems((displayParameters, output) -> {
                        output.accept(ModItems.ELECTRITE_DUST.get());
                        output.accept(ModItems.ELECTRITE_INGOT.get());

                        output.accept(ModItems.EMPIRITIC_CRYSTAL.get());
                        output.accept(ModItems.EMPIRITIC_DUST.get());
                        output.accept(ModItems.PRINTED_EMPIRITIC_PROCESSOR.get());
                        output.accept(ModItems.EMPIRITIC_PROCESSOR.get());

                        output.accept(ModItems.MOLECULAR_STACK_CARD.get());
                        output.accept(ModItems.ADVANCED_SPEED_CARD.get());
                        output.accept(ModItems.EXPANSION_CARD.get());

                        output.accept(ModItems.CELL_COMPONENT_1024K.get());
                        output.accept(ModItems.CELL_COMPONENT_4096K.get());
                        output.accept(ModItems.CELL_COMPONENT_16384K.get());
                        output.accept(ModItems.CELL_COMPONENT_65536K.get());
                        output.accept(ModItems.CELL_COMPONENT_262144K.get());
                        output.accept(ModItems.ADVANCED_ITEM_CELL_HOUSING.get());

                        output.accept(ModItems.ITEM_STORAGE_CELL_1024K.get());
                        output.accept(ModItems.ITEM_STORAGE_CELL_4096K.get());
                        output.accept(ModItems.ITEM_STORAGE_CELL_16384K.get());
                        output.accept(ModItems.ITEM_STORAGE_CELL_65536K.get());
                        output.accept(ModItems.ITEM_STORAGE_CELL_262144K.get());

                        output.accept(ModBlocks.ADVANCED_CRAFTING_UNIT.get());
                        output.accept(ModBlocks.CRAFTING_STORAGE_1024K.get());
                        output.accept(ModBlocks.CRAFTING_STORAGE_4096K.get());
                        output.accept(ModBlocks.CRAFTING_STORAGE_16384K.get());
                        output.accept(ModBlocks.CRAFTING_STORAGE_65536K.get());
                        output.accept(ModBlocks.CRAFTING_STORAGE_262144K.get());

                        output.accept(ModBlocks.ADVANCED_PATTERN_PROVIDER.get());
                        output.accept(ModItems.ADVANCED_PATTERN_PROVIDER.get());
                    }).build());

    public static void register(IEventBus eventBus) {
        TABS.register(eventBus);
    }
}
