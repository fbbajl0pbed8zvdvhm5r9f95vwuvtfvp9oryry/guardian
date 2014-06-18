package net.minecraft.network;

import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;

enum NetworkProtocol__7424309 {
    NetworkProtocol__7424309(int var3) {
        this.register(PacketFlow.SERVERBOUND, HandshakeC2SPacket.class);
    }
}

