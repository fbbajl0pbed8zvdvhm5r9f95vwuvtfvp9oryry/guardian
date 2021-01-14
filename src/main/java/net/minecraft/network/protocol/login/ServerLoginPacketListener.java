package net.minecraft.network.protocol.login;

import net.minecraft.network.PacketListener;

/**
 * PacketListener for the server side of the LOGIN protocol.
 */
public interface ServerLoginPacketListener extends PacketListener {
    void handleHello(ServerboundHelloPacket packet);

    void handleKey(ServerboundKeyPacket packet);

    void handleCustomQueryPacket(ServerboundCustomQueryPacket packet);
}

