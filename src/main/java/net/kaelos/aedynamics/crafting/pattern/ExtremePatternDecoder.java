package net.kaelos.aedynamics.crafting.pattern;

import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.IPatternDetailsDecoder;
import appeng.api.stacks.AEItemKey;
import net.kaelos.aedynamics.item.ExtremePatternItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class ExtremePatternDecoder implements IPatternDetailsDecoder {
    public static final ExtremePatternDecoder INSTANCE = new ExtremePatternDecoder();

    private ExtremePatternDecoder() {}

    @Override
    public boolean isEncodedPattern(ItemStack stack) {
        return stack.getItem() instanceof ExtremePatternItem;
    }

    @Override
    public @Nullable IPatternDetails decodePattern(AEItemKey what, Level level) {
        if (what == null || !(what.getItem() instanceof ExtremePatternItem) || level == null) {
            return null;
        }

        try {
            return new ExtremePatternDetails(what, level);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public @Nullable IPatternDetails decodePattern(ItemStack what, Level level, boolean tryRecovery) {
        AEItemKey key = AEItemKey.of(what);
        return decodePattern(key, level);
    }
}
