package net.minecraft.network;

import net.minecraft.network.packet.c2s.query.PingC2SPacket;
import net.minecraft.network.packet.c2s.query.ServerStatusC2SPacket;
import net.minecraft.network.packet.s2c.query.PingS2CPacket;
import net.minecraft.network.packet.s2c.query.ServerStatusS2CPacket;

enum NetworkProtocol__28714044 {
    NetworkProtocol__28714044(int var3) {
        this.registerC2S(0, ServerStatusC2SPacket.class);
        this.registerS2C(0, ServerStatusS2CPacket.class);
        this.registerC2S(1, PingC2SPacket.class);
        this.registerS2C(1, PingS2CPacket.class);
    }
}

