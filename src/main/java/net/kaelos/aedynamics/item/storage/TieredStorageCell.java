package net.kaelos.aedynamics.item.storage;

import appeng.api.config.FuzzyMode;
import appeng.api.ids.AEComponents;
import appeng.api.stacks.AEKeyType;
import appeng.api.storage.StorageCells;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.IBasicCellItem;
import appeng.core.localization.GuiText;
import appeng.core.localization.PlayerMessages;
import appeng.core.localization.Tooltips;
import appeng.me.cells.BasicCellInventory;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import appeng.util.InteractionUtil;
import net.kaelos.aedynamics.AED;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class TieredStorageCell extends Item implements IBasicCellItem {
    protected final ItemLike coreItem;
    protected final ItemLike housingItem;
    protected final double idleDrain;
    protected final int totalBytes;
    protected final int bytesPerType;
    private final AEKeyType keyType;

    protected final int totalTypes;

    public TieredStorageCell(
            Properties properties, ItemLike coreItem, ItemLike housingItem, double idleDrain,
            int totalBytes, int bytesPerType, int totalTypes, AEKeyType keyType
    ) {
        super(properties.stacksTo(1));
        this.coreItem = coreItem;
        this.housingItem = housingItem;
        this.idleDrain = idleDrain;
        this.totalBytes = totalBytes * 1024;
        this.totalTypes = totalTypes;
        this.bytesPerType = bytesPerType;
        this.keyType = keyType;
    }

    @Override
    public AEKeyType getKeyType() {
        return this.keyType;
    }

    @Override
    public int getBytes(ItemStack cellItem) {
        return this.totalBytes;
    }

    @Override
    public int getBytesPerType(ItemStack cellItem) {
        return this.bytesPerType;
    }

    @Override
    public int getTotalTypes(ItemStack cellItem) {
        return this.totalTypes;
    }

    @Override
    public double getIdleDrain() {
        return this.idleDrain;
    }

    @Override
    public FuzzyMode getFuzzyMode(ItemStack stack) {
        return stack.getOrDefault(AEComponents.STORAGE_CELL_FUZZY_MODE, FuzzyMode.IGNORE_ALL);
    }

    @Override
    public void setFuzzyMode(ItemStack stack, FuzzyMode fzMode) {
        stack.set(AEComponents.STORAGE_CELL_FUZZY_MODE, fzMode);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.disassembleDrive(stack, level, player)) {
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
        }
        return InteractionResultHolder.pass(stack);
    }

    private boolean disassembleDrive(ItemStack stack, Level level, Player player) {
        if (!InteractionUtil.isInAlternateUseMode(player)) {
            return false;
        }

        if (level.isClientSide()) {
            return false;
        }

        var playerInventory = player.getInventory();
        if (playerInventory.getSelected() != stack) {
            return false;
        }

        var inv = StorageCells.getCellInventory(stack, null);
        if (inv != null && !inv.getAvailableStacks().isEmpty()) {
            player.displayClientMessage(PlayerMessages.OnlyEmptyCellsCanBeDisassembled.text(), true);
            return false;
        }

        playerInventory.setItem(playerInventory.selected, ItemStack.EMPTY);

        // Drop core and housing
        playerInventory.placeItemBackInInventory(new ItemStack(this.coreItem));
        playerInventory.placeItemBackInInventory(new ItemStack(this.housingItem));

        // Drop upgrades
        getUpgrades(stack).forEach(playerInventory::placeItemBackInInventory);

        return true;
    }

    @Override
    public @NotNull InteractionResult onItemUseFirst(@NotNull ItemStack stack, @NotNull UseOnContext context) {
        return this.disassembleDrive(stack, context.getLevel(), context.getPlayer())
                ? InteractionResult.sidedSuccess(context.getLevel().isClientSide())
                : InteractionResult.PASS;
    }

    public static int getColor(ItemStack stack, int tintIndex) {
        if (tintIndex == 1) {
            // Determine LED color
            var cellInv = StorageCells.getCellInventory(stack, null);
            var cellStatus = cellInv != null ? cellInv.getStatus() : CellState.EMPTY;
            return 0xFF000000 | cellStatus.getStateColor();
        } else {
            // White
            return 0xFFFFFFFF;
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);

        long totalUsedBytes = 0;
        long storedTypes = 0;

        var cellInv = StorageCells.getCellInventory(stack, null);
        if (cellInv instanceof BasicCellInventory basicInv) {
            totalUsedBytes = basicInv.getUsedBytes();
            storedTypes = basicInv.getStoredItemTypes();
        }

        tooltip.add(Tooltips.bytesUsed(totalUsedBytes, this.totalBytes));

        boolean isUnlimited = this.totalTypes == Integer.MAX_VALUE;
        double ratio = isUnlimited ? 0.0 : (double) storedTypes / this.totalTypes;

        Component maxTypesText = isUnlimited
                ? Component.translatable("gui." + AED.MOD_ID + ".types_infinity").withStyle(Tooltips.NUMBER_TEXT)
                : Tooltips.ofNumber(this.totalTypes);

        Component typesTooltip = Tooltips.of(
                Tooltips.ofUnformattedNumberWithRatioColor(storedTypes, ratio, false),
                Tooltips.of(" "),
                Tooltips.of(GuiText.Of),
                Tooltips.of(" "),
                maxTypesText,
                Tooltips.of(" "),
                Tooltips.of(GuiText.Types)
        );
        tooltip.add(typesTooltip);
    }
}
