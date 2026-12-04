package net.kaelos.aedynamics.client.screen;

import appeng.api.config.LockCraftingMode;
import appeng.api.config.Setting;
import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.api.upgrades.Upgrades;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.Icon;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import appeng.client.gui.widgets.SettingToggleButton;
import appeng.client.gui.widgets.TabButton;
import appeng.client.gui.widgets.ToggleButton;
import appeng.core.localization.GuiText;
import appeng.core.sync.network.NetworkHandler;
import appeng.core.sync.packets.ConfigButtonPacket;
import appeng.core.sync.packets.SwitchGuisPacket;
import appeng.menu.SlotSemantics;
import appeng.menu.implementations.PriorityMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.helpers.patternprovider.AdvancedPatternProviderLockReason;
import net.kaelos.aedynamics.menu.AdvancedPatternProviderMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;

public class AdvancedPatternProviderScreen<C extends AdvancedPatternProviderMenu> extends AEBaseScreen<C> {
    private final SettingToggleButton<YesNo> blockingModeButton;
    private final SettingToggleButton<LockCraftingMode> lockCraftingModeButton;
    private final ToggleButton showInPatternAccessTerminalButton;
    private final List<AbstractWidget> leftToolbarButtons = new ArrayList<>();
    private final AdvancedPatternProviderLockReason lockReason;

    public AdvancedPatternProviderScreen(C menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);

        ModernAe2Ui.clearLegacySlotIcons(menu.getSlots(SlotSemantics.ENCODED_PATTERN));

        this.blockingModeButton = addStyledSettingButton(Settings.BLOCKING_MODE, YesNo.NO);
        this.lockCraftingModeButton = addStyledSettingButton(Settings.LOCK_CRAFTING_MODE, LockCraftingMode.NONE);

        var priorityButton = new TabButton(
                Icon.WRENCH,
                GuiText.Priority.text(),
                btn -> NetworkHandler.instance().sendToServer(SwitchGuisPacket.openSubMenu(PriorityMenu.TYPE))
        ) {
            @Override
            public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
                ModernAe2Ui.renderTabButton(
                        guiGraphics,
                        this,
                        this.isSelected()
                );
            }
        };

        priorityButton.setWidth(ModernAe2Ui.TAB_BUTTON_SIZE);
        priorityButton.setHeight(ModernAe2Ui.TAB_BUTTON_SIZE);
        this.widgets.add("openPriority", priorityButton);

        this.showInPatternAccessTerminalButton = new ToggleButton(
                Icon.PATTERN_ACCESS_SHOW,
                Icon.PATTERN_ACCESS_HIDE,
                GuiText.PatternAccessTerminal.text(),
                GuiText.PatternAccessTerminalHint.text(),
                btn -> selectNextAdvancedPatternProviderMode()
        ) {
            @Override
            public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
                ModernAe2Ui.renderToolbarButton(guiGraphics, this, this.getIcon());
            }
        };
        registerLeftToolbarButton(this.showInPatternAccessTerminalButton);

        this.lockReason = new AdvancedPatternProviderLockReason(this);
        this.widgets.add("lockReason", this.lockReason);

        this.widgets.add("upgrades", new StyledUpgradesPanel(
                menu.getSlots(SlotSemantics.UPGRADE),
                this::getCompatibleUpgrades));
    }

    private <T extends Enum<T>> SettingToggleButton<T> addStyledSettingButton(Setting<T> setting, T defaultValue) {
        var button = new ServerSettingToggleButton<>(setting, defaultValue) {
            @Override
            public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
                ModernAe2Ui.renderToolbarButton(guiGraphics, this, this.getIcon());
            }
        };

        registerLeftToolbarButton(button);
        return button;
    }

    private void registerLeftToolbarButton(Button button) {
        button.setWidth(ModernAe2Ui.TOOLBAR_BUTTON_WIDTH);
        button.setHeight(ModernAe2Ui.TOOLBAR_BUTTON_HEIGHT);
        this.addToLeftToolbar(button);
        this.leftToolbarButtons.add(button);
    }

    @Override
    public void drawBG(GuiGraphics guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY, float partialTicks) {
        super.drawBG(guiGraphics, offsetX, offsetY, mouseX, mouseY, partialTicks);

        ModernAe2Ui.drawLeftToolbarPanel(guiGraphics, offsetX, offsetY, this.leftToolbarButtons);

        RenderSystem.enableBlend();
        for (Slot slot : this.menu.getSlots(SlotSemantics.ENCODED_PATTERN)) {
            if (!slot.hasItem()) {
                ModernAe2Ui.blitSlotIcon(
                        guiGraphics,
                        offsetX + slot.x,
                        offsetY + slot.y,
                        ModernAe2Ui.SLOT_ICON_ENCODED_PATTERN_V
                );
            }

            if (!slot.isActive()) {
                guiGraphics.fill(
                        offsetX + slot.x - 1,
                        offsetY + slot.y - 1,
                        offsetX + slot.x + 17,
                        offsetY + slot.y + 17,
                        ModernAe2Ui.LOCKED_SLOT_OVERLAY_COLOR
                );
            }
        }

        RenderSystem.disableBlend();
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        this.lockReason.setVisible(this.menu.getLockCraftingMode() != LockCraftingMode.NONE);
        this.blockingModeButton.set(this.menu.getBlockingMode());
        this.lockCraftingModeButton.set(this.menu.getLockCraftingMode());
        this.showInPatternAccessTerminalButton.setState(this.menu.getShowInAccessTerminal() == YesNo.YES);
    }

    private void selectNextAdvancedPatternProviderMode() {
        boolean backwards = isHandlingRightClick();
        NetworkHandler.instance().sendToServer(new ConfigButtonPacket(Settings.PATTERN_ACCESS_TERMINAL, backwards));
    }

    private List<Component> getCompatibleUpgrades() {
        var list = new ArrayList<Component>();
        list.add(GuiText.CompatibleUpgrades.text());
        list.addAll(Upgrades.getTooltipLinesForMachine(ModBlocks.ADVANCED_PATTERN_PROVIDER.get().asItem()));
        return list;
    }
}
