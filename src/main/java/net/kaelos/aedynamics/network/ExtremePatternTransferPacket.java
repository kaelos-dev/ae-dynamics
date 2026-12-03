package net.kaelos.aedynamics.network;

import net.kaelos.aedynamics.menu.ExtremePatternTerminalMenu;
import net.kaelos.aedynamics.compat.avaritia.ExtremeRecipeHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ExtremePatternTransferPacket {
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

    public static void encode(ExtremePatternTransferPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.containerId);
        for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
            buf.writeItem(msg.items[i]);
        }
    }

    public static ExtremePatternTransferPacket decode(FriendlyByteBuf buf) {
        int containerId = buf.readVarInt();
        ItemStack[] items = new ItemStack[ExtremeRecipeHelper.GRID_SLOTS];
        for (int i = 0; i < ExtremeRecipeHelper.GRID_SLOTS; i++) {
            items[i] = buf.readItem();
        }

        return new ExtremePatternTransferPacket(containerId, items);
    }

    public static void handle(ExtremePatternTransferPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ServerPlayer player = ctx.getSender();
        if (player != null && player.containerMenu instanceof ExtremePatternTerminalMenu menu
                && menu.containerId == msg.containerId) {
            menu.setGridFromTransfer(msg.items);
        }

        ctx.setPacketHandled(true);
    }
}
