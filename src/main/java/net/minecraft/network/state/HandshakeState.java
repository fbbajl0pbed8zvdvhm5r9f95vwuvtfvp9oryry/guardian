package net.minecraft.network.state;

import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;

enum HandshakeState {
    HandshakeState(int var3) {
        this.registerClientToServer(0, HandshakeC2SPacket.class);
    }
}

