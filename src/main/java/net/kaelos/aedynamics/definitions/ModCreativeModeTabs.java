package net.kaelos.aedynamics.definitions;

import appeng.block.crafting.CraftingUnitBlock;
import net.kaelos.aedynamics.AED;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeModeTabs {
    public static DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AED.MOD_ID);

    @SuppressWarnings("unused")
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab." + AED.MOD_ID + ".main"))
                    .icon(() -> new ItemStack(ModItems.ADVANCED_ITEM_CELL_HOUSING.get()))
                    .displayItems(((itemDisplayParameters, output) -> {
                        ModItems.getGroup(ModItems.ItemGroup.RESOURCES).forEach(output::accept);
                        ModItems.getGroup(ModItems.ItemGroup.COMPONENT).forEach(output::accept);
                        ModItems.getGroup(ModItems.ItemGroup.CELL).forEach(output::accept);
                        ModItems.getGroup(ModItems.ItemGroup.CARD).forEach(output::accept);
                        ModItems.getGroup(ModItems.ItemGroup.EXTREME).forEach(output::accept);

                        output.accept(ModBlocks.ADVANCED_PATTERN_PROVIDER.get());
                        output.accept(ModItems.ADVANCED_PATTERN_PROVIDER.get());
                        output.accept(ModBlocks.ADVANCED_CRAFTING_MONITOR.get());
                        output.accept(ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get());

                        ModBlocks.getBlocks(CraftingUnitBlock.class).forEach(output::accept);
                    })).build());

    public static void register(IEventBus eventBus) {
        TABS.register(eventBus);
    }

    private ModCreativeModeTabs() {}
}
