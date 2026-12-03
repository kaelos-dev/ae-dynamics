package net.kaelos.aedynamics.item;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.core.definitions.AEItems;
import appeng.util.InteractionUtil;
import net.kaelos.aedynamics.compat.avaritia.ExtremeRecipeHelper;
import net.kaelos.aedynamics.crafting.pattern.ExtremePatternDetails;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ExtremePatternItem extends Item {
    public ExtremePatternItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public ItemStack encode(ResourceLocation recipeId, ItemStack[] gridInputs, ItemStack output) {
        ItemStack stack = new ItemStack(this);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(ExtremePatternDetails.NBT_RECIPE, recipeId.toString());

        ListTag inList = new ListTag();
        for (int slot = 0; slot < Math.min(gridInputs.length, ExtremeRecipeHelper.GRID_SLOTS); slot++) {
            ItemStack input = gridInputs[slot];
            if (!input.isEmpty()) {
                CompoundTag itemTag = input.copyWithCount(1).save(new CompoundTag());
                itemTag.putInt(ExtremePatternDetails.NBT_SLOT, slot);
                inList.add(itemTag);
            }
        }

        tag.put(ExtremePatternDetails.NBT_INPUTS, inList);
        tag.put(ExtremePatternDetails.NBT_OUTPUT, output.save(new CompoundTag()));
        return stack;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (InteractionUtil.isInAlternateUseMode(player)) {
            if (!level.isClientSide()) {
                player.setItemInHand(hand, AEItems.BLANK_PATTERN.stack(stack.getCount()));
            }
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public @NotNull InteractionResult onItemUseFirst(@NotNull ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && InteractionUtil.isInAlternateUseMode(player)) {
            if (!context.getLevel().isClientSide()) {
                player.setItemInHand(context.getHand(), AEItems.BLANK_PATTERN.stack(stack.getCount()));
            }
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> lines, @NotNull TooltipFlag flags) {
        if (level == null) {
            return;
        }

        var details = PatternDetailsHelper.decodePattern(stack, level);
        if (details instanceof ExtremePatternDetails extreme) {
            var out = extreme.getPrimaryOutput();
            lines.add(Component.translatable("gui.aedynamics.crafts", out.what().getDisplayName())
                    .append(" x" + out.amount())
                    .withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.translatable("gui.aedynamics.invalid_pattern").withStyle(ChatFormatting.RED));
        }
    }
}
