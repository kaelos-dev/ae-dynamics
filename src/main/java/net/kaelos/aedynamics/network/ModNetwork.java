package net.kaelos.aedynamics.network;

import net.kaelos.aedynamics.AED;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private ModNetwork() {}

    @SuppressWarnings("UnusedAssignment")
    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(ExtremePatternTransferPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ExtremePatternTransferPacket::encode)
                .decoder(ExtremePatternTransferPacket::decode)
                .consumerMainThread(ExtremePatternTransferPacket::handle)
                .add();
    }
}
