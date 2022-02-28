package net.minecraft.network.protocol.login;

import net.minecraft.network.protocol.game.ServerPacketListener;

/**
 * PacketListener for the server side of the LOGIN protocol.
 */
public interface ServerLoginPacketListener extends ServerPacketListener {
    void handleHello(ServerboundHelloPacket packet);

    void handleKey(ServerboundKeyPacket packet);

    void handleCustomQueryPacket(ServerboundCustomQueryPacket packet);
}

