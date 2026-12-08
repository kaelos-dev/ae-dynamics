package net.kaelos.aedynamics.client.screen;

import appeng.api.config.ActionItems;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ActionButton;
import net.kaelos.aedynamics.menu.ExtremePatternTerminalMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ExtremePatternTerminalScreen extends AEBaseScreen<ExtremePatternTerminalMenu> {
    public ExtremePatternTerminalScreen(ExtremePatternTerminalMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);

        this.widgets.add("clearPattern", new ActionButton(ActionItems.CLOSE, menu::clear));
        this.widgets.add("encodePattern", new ActionButton(ActionItems.ENCODE, menu::encode));
    }
}
