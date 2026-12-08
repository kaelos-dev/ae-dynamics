package net.kaelos.aedynamics.definitions;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.style.StyleManager;
import appeng.menu.AEBaseMenu;
import net.kaelos.aedynamics.client.screen.ExtremePatternTerminalScreen;
import net.kaelos.aedynamics.client.screen.provider.AdvancedPatternProviderScreen;
import net.kaelos.aedynamics.client.screen.molecularassembler.ExtremeMolecularAssemblerScreen;
import net.kaelos.aedynamics.menu.ExtremePatternTerminalMenu;
import net.kaelos.aedynamics.menu.provider.AdvancedPatternProviderMenu;
import net.kaelos.aedynamics.menu.molecularassembler.ExtremeMolecularAssemblerMenu;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public final class ModScreens {
    private ModScreens() {}

    public static void init(RegisterMenuScreensEvent event) {
        register(event, AdvancedPatternProviderMenu.TYPE, AdvancedPatternProviderScreen<AdvancedPatternProviderMenu>::new, "/screens/advanced_pattern_provider.json");
        register(event, ExtremePatternTerminalMenu.TYPE, ExtremePatternTerminalScreen::new, "/screens/extreme_pattern_terminal.json");
        register(event, ExtremeMolecularAssemblerMenu.TYPE, ExtremeMolecularAssemblerScreen::new, "/screens/extreme_molecular_assembler.json");
    }

    public static <M extends AEBaseMenu, U extends AEBaseScreen<M>> void register(
            RegisterMenuScreensEvent event,
            MenuType<M> type,
            StyledScreenFactory<M, U> factory,
            String stylePath
    ) {
        event.register(type, (M menu, Inventory playerInv, Component title) -> {
            var style = StyleManager.loadStyleDoc(stylePath);
            return factory.create(menu, playerInv, title, style);
        });
    }

    @FunctionalInterface
    public interface StyledScreenFactory<T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>> {
        U create(T menu, Inventory playerInventory, Component title, ScreenStyle style);
    }
}
