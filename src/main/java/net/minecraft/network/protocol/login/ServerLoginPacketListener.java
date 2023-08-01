package net.minecraft.network.protocol.login;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.game.ServerPacketListener;

public interface ServerLoginPacketListener extends ServerPacketListener {
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.LOGIN;
    }

    void handleHello(ServerboundHelloPacket var1);

    void handleKey(ServerboundKeyPacket var1);

    void handleCustomQueryPacket(ServerboundCustomQueryAnswerPacket var1);

    void handleLoginAcknowledgement(ServerboundLoginAcknowledgedPacket var1);
}

