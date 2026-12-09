package net.kaelos.aedynamics.crafting.pattern;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import net.kaelos.aedynamics.compat.avaritia.ExtremeRecipeHelper;
import net.kaelos.aedynamics.definitions.ModDataComponents;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ExtremePatternDetails implements IPatternDetails {
    public static final String NBT_RECIPE = "recipe";
    public static final String NBT_INPUTS = "in";
    public static final String NBT_OUTPUT = "out";
    public static final String NBT_SLOT = "slot";

    private final AEItemKey definition;
    private final Identifier recipeId;
    @Nullable
    private final Recipe<CraftingInput> recipe;
    private final int[] inputSlots;
    private final IInput[] inputs;
    private final List<GenericStack> outputs;

    public ExtremePatternDetails(AEItemKey definition, Level level) {
        this.definition = Objects.requireNonNull(definition, "definition");
        CustomData customData = definition.get(ModDataComponents.EXTREME_PATTERN_DATA.get());
        CompoundTag tag = customData != null ? customData.copyTag() : null;
        String recipeStr = tag != null ? tag.getString(NBT_RECIPE).orElse("") : "";
        if (tag == null || recipeStr.isEmpty()) {
            throw new IllegalArgumentException("Missing recipe id in extreme pattern data");
        }

        this.recipeId = Identifier.tryParse(recipeStr);
        if (level instanceof ServerLevel) {
            this.recipe = ExtremeRecipeHelper.findRecipeById(level, this.recipeId)
                    .orElseThrow(() -> new IllegalStateException("Unknown extreme crafting recipe: " + this.recipeId));
        } else {
            this.recipe = null;
        }

        var ops = level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        ListTag inList = tag.getListOrEmpty(NBT_INPUTS);
        List<Integer> slotList = new ArrayList<>();
        List<IInput> inputList = new ArrayList<>();

        for (int i = 0; i < inList.size(); i++) {
            var entryOpt = inList.getCompound(i);
            if (entryOpt.isEmpty()) {
                continue;
            }
            CompoundTag entry = entryOpt.get();
            int slot = entry.getIntOr(NBT_SLOT, -1);
            if (slot < 0 || slot >= ExtremeRecipeHelper.GRID_SLOTS) {
                continue;
            }

            ItemStack stack = ItemStack.CODEC.parse(ops, entry).result().orElse(ItemStack.EMPTY);
            if (stack.isEmpty()) {
                continue;
            }

            AEItemKey key = AEItemKey.of(stack);
            if (key == null) {
                continue;
            }

            slotList.add(slot);
            inputList.add(new SlotInput(key));
        }

        if (inputList.isEmpty()) {
            throw new IllegalStateException("Extreme pattern has no inputs");
        }

        this.inputSlots = slotList.stream().mapToInt(Integer::intValue).toArray();
        this.inputs = inputList.toArray(IInput[]::new);

        ItemStack outStack = tag.getCompound(NBT_OUTPUT)
                .flatMap(outTag -> ItemStack.CODEC.parse(ops, outTag).result())
                .orElse(ItemStack.EMPTY);
        if (outStack.isEmpty() && this.recipe != null) {
            outStack = ExtremeRecipeHelper.assembleRecipe(this.recipe, ExtremeRecipeHelper.createGridContainer(), level);
        }

        AEItemKey outKey = AEItemKey.of(outStack);
        if (outKey == null || outStack.isEmpty()) {
            throw new IllegalStateException("Extreme pattern has empty output");
        }

        this.outputs = List.of(new GenericStack(outKey, outStack.getCount()));
    }

    @Override
    public AEItemKey getDefinition() {
        return this.definition;
    }

    @Override
    public IInput[] getInputs() {
        return this.inputs;
    }

    @Override
    public List<GenericStack> getOutputs() {
        return this.outputs;
    }

    @Override
    public boolean supportsPushInputsToExternalInventory() {
        return false;
    }

    public int getInputSlot(int inputIndex) {
        return this.inputSlots[inputIndex];
    }

    public ItemStack assemble(CraftingContainer container, Level level) {
        if (this.recipe == null) {
            return ItemStack.EMPTY;
        }
        return ExtremeRecipeHelper.assembleRecipe(this.recipe, container, level);
    }

    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        if (this.recipe == null) {
            return NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        }
        return ExtremeRecipeHelper.getRemainingItems(this.recipe, container);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof ExtremePatternDetails other && other.definition.equals(this.definition);
    }

    @Override
    public int hashCode() {
        return this.definition.hashCode();
    }

    private record SlotInput(AEItemKey key) implements IInput {
        @Override
        public GenericStack[] getPossibleInputs() {
            return new GenericStack[]{new GenericStack(this.key, 1)};
        }

        @Override
        public long getMultiplier() {
            return 1;
        }

        @Override
        public boolean isValid(AEKey input, Level level) {
            return this.key.equals(input);
        }

        @Override
        public @Nullable AEKey getRemainingKey(AEKey template) {
            return null;
        }
    }
}
