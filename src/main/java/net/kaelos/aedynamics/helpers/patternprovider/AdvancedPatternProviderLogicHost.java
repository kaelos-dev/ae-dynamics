package net.kaelos.aedynamics.helpers.patternprovider;

import appeng.helpers.patternprovider.PatternProviderLogicHost;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocator;
import net.kaelos.aedynamics.menu.AdvancedPatternProviderMenu;
import net.minecraft.world.entity.player.Player;

public interface AdvancedPatternProviderLogicHost extends PatternProviderLogicHost {
    @Override
    AdvancedPatternProviderLogic getLogic();

    @Override
    default void openMenu(Player player, MenuLocator locator) {
        MenuOpener.open(AdvancedPatternProviderMenu.TYPE, player, locator);
    }

    @Override
    default void returnToMainMenu(Player player, ISubMenu subMenu) {
        MenuOpener.returnTo(AdvancedPatternProviderMenu.TYPE, player, subMenu.getLocator());
    }
}
