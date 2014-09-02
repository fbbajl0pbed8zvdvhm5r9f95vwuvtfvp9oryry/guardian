package net.minecraft;

import net.minecraft.network.NetworkSide;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;

enum class_4890 {
    class_4890(int var3) {
        this.register(NetworkSide.SERVERBOUND, HandshakeC2SPacket.class);
    }
}

