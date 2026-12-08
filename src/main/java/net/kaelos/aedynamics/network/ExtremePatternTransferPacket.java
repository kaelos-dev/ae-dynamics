package net.kaelos.aedynamics.network;

import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.compat.avaritia.ExtremeRecipeHelper;
import net.kaelos.aedynamics.menu.ExtremePatternTerminalMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class ExtremePatternTransferPacket implements CustomPacketPayload {
    public static final Type<ExtremePatternTransferPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "extreme_pattern_transfer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ExtremePatternTransferPacket> STREAM_CODEC =
            StreamCodec.of(ExtremePatternTransferPacket::encode, ExtremePatternTransferPacket::decode);

    private final int containerId;
    private final ItemStack[] items;

    public ExtremePatternTransferPacket(int containerId, ItemStack[] items) {
        this.containerId = containerId;
        this.items = new ItemStack[ExtremeRecipeHelper.GRID_SLOTS];
        for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
            ItemStack stack = (items != null && i < items.length && items[i] != null) ? items[i] : ItemStack.EMPTY;
            this.items[i] = stack.copy();
        }
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void encode(RegistryFriendlyByteBuf buf, ExtremePatternTransferPacket msg) {
        buf.writeVarInt(msg.containerId);
        for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, msg.items[i]);
        }
    }

    private static ExtremePatternTransferPacket decode(RegistryFriendlyByteBuf buf) {
        int containerId = buf.readVarInt();
        ItemStack[] items = new ItemStack[ExtremeRecipeHelper.GRID_SLOTS];
        for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
            items[i] = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
        }
        return new ExtremePatternTransferPacket(containerId, items);
    }

    public static void handle(ExtremePatternTransferPacket msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof ExtremePatternTerminalMenu menu
                    && menu.containerId == msg.containerId) {
                menu.setGridFromTransfer(msg.items);
            }
        });
    }
}
