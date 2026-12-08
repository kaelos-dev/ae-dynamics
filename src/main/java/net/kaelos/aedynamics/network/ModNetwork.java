package net.kaelos.aedynamics.network;

import net.kaelos.aedynamics.AED;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    private ModNetwork() {}

    public static void register(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(AED.MOD_ID).versioned("1");
        registrar.playToServer(
                ExtremePatternTransferPacket.TYPE,
                ExtremePatternTransferPacket.STREAM_CODEC,
                ExtremePatternTransferPacket::handle
        );
    }
}
