package net.kaelos.aedynamics.menu.provider;

import appeng.api.config.LockCraftingMode;
import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.api.stacks.GenericStack;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import appeng.helpers.patternprovider.PatternProviderReturnInventory;
import appeng.menu.AEBaseMenu;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.slot.AppEngSlot;
import appeng.menu.slot.RestrictedInputSlot;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.helper.provider.AdvancedPatternProviderLogic;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class AdvancedPatternProviderMenu extends AEBaseMenu {
    public static final MenuType<AdvancedPatternProviderMenu> TYPE = MenuTypeBuilder
            .create((id, inv, host) -> new AdvancedPatternProviderMenu(id, inv, host), PatternProviderLogicHost.class)
            .buildUnregistered(ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "advanced_pattern_provider"));

    protected final AdvancedPatternProviderLogic logic;
    @Nullable private final IUpgradeableObject upgradeableHost;

    @GuiSync(3)
    public YesNo blockingMode = YesNo.NO;
    @GuiSync(4)
    public YesNo showInAccessTerminal = YesNo.YES;
    @GuiSync(5)
    public LockCraftingMode lockCraftingMode = LockCraftingMode.NONE;
    @GuiSync(6)
    public LockCraftingMode craftingLockedReason = LockCraftingMode.NONE;
    @GuiSync(7)
    public GenericStack unlockStack = null;

    public AdvancedPatternProviderMenu(int id, Inventory inventory, PatternProviderLogicHost host) {
        this(TYPE, id, inventory, host);
    }

    protected AdvancedPatternProviderMenu(MenuType<? extends AdvancedPatternProviderMenu> menuType, int id, Inventory inventory, PatternProviderLogicHost host) {
        super(menuType, id, inventory, host);
        this.createPlayerInventorySlots(inventory);

        if (!(host.getLogic() instanceof AdvancedPatternProviderLogic advancedLogic)) {
            throw new IllegalArgumentException("Expected AdvancedPatternProviderLogic, got " + host.getLogic());
        }

        this.logic = advancedLogic;
        this.upgradeableHost = host instanceof IUpgradeableObject u ? u : null;

        var upgrades = logic.getUpgrades();
        for (int i = 0; i < upgrades.size(); i++) {
            this.addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.UPGRADES, upgrades, i), SlotSemantics.UPGRADE);
        }

        var patternInv = logic.getPatternInv();
        for (int i = 0; i < patternInv.size(); i++) {
            var slot = new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.ENCODED_PATTERN, patternInv, i) {
                @Override
                public boolean isActive() {
                    return this.getSlotIndex() < logic.getMaxActiveSlots();
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return this.isActive() && super.mayPlace(stack);
                }
            };

            this.addSlot(slot, SlotSemantics.ENCODED_PATTERN);
        }

        var returnInv = logic.getReturnInv().createMenuWrapper();
        for (int i = 0; i < PatternProviderReturnInventory.NUMBER_OF_SLOTS; i++) {
            if (i < returnInv.size()) {
                this.addSlot(new AppEngSlot(returnInv, i), SlotSemantics.STORAGE);
            }
        }
    }

    @Nullable
    public IUpgradeableObject getUpgradeableHost() {
        return this.upgradeableHost;
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide()) {
            blockingMode = logic.getConfigManager().getSetting(Settings.BLOCKING_MODE);
            showInAccessTerminal = logic.getConfigManager().getSetting(Settings.PATTERN_ACCESS_TERMINAL);
            lockCraftingMode = logic.getConfigManager().getSetting(Settings.LOCK_CRAFTING_MODE);
            craftingLockedReason = logic.getCraftingLockedReason();
            unlockStack = logic.getUnlockStack();
        }

        super.broadcastChanges();
    }

    public YesNo getBlockingMode() {
        return blockingMode;
    }

    public LockCraftingMode getLockCraftingMode() {
        return lockCraftingMode;
    }

    public LockCraftingMode getCraftingLockedReason() {
        return craftingLockedReason;
    }

    public GenericStack getUnlockStack() {
        return unlockStack;
    }

    public YesNo getShowInAccessTerminal() {
        return showInAccessTerminal;
    }
}
