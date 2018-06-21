package net.minecraft.server.network.handler;

import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.c2s.login.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.network.packet.c2s.login.KeyC2SPacket;

public interface ServerLoginPacketHandler extends PacketHandler {
    void handleHello(HelloC2SPacket helloC2SPacket);

    void handleKey(KeyC2SPacket keyC2SPacket);

    void handleCustomPayload(CustomPayloadC2SPacket customPayloadC2SPacket);
}

