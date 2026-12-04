package net.kaelos.aedynamics.item;

import appeng.items.materials.UpgradeCardItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DynamicUpgradeCardItem extends UpgradeCardItem {
    private final String tooltipKey;

    public DynamicUpgradeCardItem(Properties properties, String tooltipKey) {
        super(properties);
        this.tooltipKey = tooltipKey;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> lines, @NotNull TooltipFlag advancedTooltips) {
        lines.add(Component.translatable(this.tooltipKey).withStyle(ChatFormatting.GRAY));
        lines.add(Component.empty());
        super.appendHoverText(stack, level, lines, advancedTooltips);
    }
}
