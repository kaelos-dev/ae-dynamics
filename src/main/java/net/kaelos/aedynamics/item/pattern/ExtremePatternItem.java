package net.kaelos.aedynamics.item.pattern;

import appeng.api.crafting.PatternDetailsTooltip;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.core.localization.GuiText;
import appeng.crafting.pattern.EncodedPatternItem;
import net.kaelos.aedynamics.compat.avaritia.ExtremeRecipeHelper;
import net.kaelos.aedynamics.crafting.pattern.ExtremePatternDetails;
import net.kaelos.aedynamics.definitions.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public class ExtremePatternItem extends EncodedPatternItem<ExtremePatternDetails> {
    public ExtremePatternItem(Properties properties) {
        super(
                properties,
                ExtremePatternDetails::new,
                (stack, level, err, flags) -> new PatternDetailsTooltip(PatternDetailsTooltip.OUTPUT_TEXT_CRAFTS)
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flags) {
        var level = context.level();
        if (level == null) {
            return;
        }

        var details = decode(stack, level);
        if (details instanceof ExtremePatternDetails extreme) {
            var label = Component.empty().append(GuiText.Crafts.text())
                    .append(": ").withStyle(ChatFormatting.GRAY);
            var and = Component.literal(" ").append(GuiText.And.text())
                    .append(" ").withStyle(ChatFormatting.GRAY);
            var with = GuiText.With.text().copy().append(": ").withStyle(ChatFormatting.GRAY);

            var out = extreme.getPrimaryOutput();
            lines.accept(Component.empty().append(label).append(getTooltipEntryLine(out)));

            Map<AEItemKey, Long> groupedInputs = new LinkedHashMap<>();
            for (var input : extreme.getInputs()) {
                var possible = input.getPossibleInputs();
                if (possible.length > 0 && possible[0].what() instanceof AEItemKey itemKey) {
                    groupedInputs.merge(itemKey, possible[0].amount(), Long::sum);
                }
            }

            boolean first = true;
            for (var entry : groupedInputs.entrySet()) {
                lines.accept(Component.empty()
                        .append(first ? with : and)
                        .append(getTooltipEntryLine(new GenericStack(entry.getKey(), entry.getValue()))));
                first = false;
            }
        } else {
            lines.accept(GuiText.InvalidPattern.text().copy().withStyle(ChatFormatting.RED));
        }
    }

    public ItemStack encode(Identifier recipeId, ItemStack[] gridInputs, ItemStack output, HolderLookup.Provider registries) {
        ItemStack stack = new ItemStack(this);
        CompoundTag tag = new CompoundTag();
        tag.putString(ExtremePatternDetails.NBT_RECIPE, recipeId.toString());

        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        ListTag inList = new ListTag();
        for (int slot = 0; slot < Math.min(gridInputs.length, ExtremeRecipeHelper.GRID_SLOTS); slot++) {
            ItemStack input = gridInputs[slot];
            if (!input.isEmpty()) {
                var encoded = ItemStack.CODEC.encodeStart(ops, input.copyWithCount(1)).result();
                if (encoded.isPresent() && encoded.get() instanceof CompoundTag itemTag) {
                    itemTag.putInt(ExtremePatternDetails.NBT_SLOT, slot);
                    inList.add(itemTag);
                }
            }
        }

        tag.put(ExtremePatternDetails.NBT_INPUTS, inList);
        ItemStack.CODEC.encodeStart(ops, output).result().ifPresent(outTag -> tag.put(ExtremePatternDetails.NBT_OUTPUT, outTag));
        stack.set(ModDataComponents.EXTREME_PATTERN_DATA.get(), CustomData.of(tag));
        return stack;
    }
}
