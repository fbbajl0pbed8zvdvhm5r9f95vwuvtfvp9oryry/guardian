package net.minecraft.network.protocol.login;

import net.minecraft.network.PacketListener;

/**
 * PacketListener for the client side of the LOGIN protocol.
 */
public interface ClientLoginPacketListener extends PacketListener {
    void handleHello(ClientboundHelloPacket packet);

    void handleGameProfile(ClientboundGameProfilePacket packet);

    void handleDisconnect(ClientboundLoginDisconnectPacket packet);

    void handleCompression(ClientboundLoginCompressionPacket packet);

    void handleCustomQuery(ClientboundCustomQueryPacket packet);
}

