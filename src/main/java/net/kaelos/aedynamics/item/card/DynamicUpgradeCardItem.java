package net.kaelos.aedynamics.item.card;

import appeng.items.materials.UpgradeCardItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class DynamicUpgradeCardItem extends UpgradeCardItem {
    private final String tooltipKey;

    public DynamicUpgradeCardItem(Properties properties, String tooltipKey) {
        super(properties);
        this.tooltipKey = tooltipKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(this.tooltipKey).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.empty());
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
