package net.minecraft.network;

import net.minecraft.network.packet.c2s.query.PingC2SPacket;
import net.minecraft.network.packet.c2s.query.ServerStatusC2SPacket;
import net.minecraft.network.packet.s2c.query.PingS2CPacket;
import net.minecraft.network.packet.s2c.query.ServerStatusS2CPacket;

enum NetworkProtocol__28714044 {
    NetworkProtocol__28714044(int var3) {
        this.register(PacketFlow.SERVERBOUND, ServerStatusC2SPacket.class);
        this.register(PacketFlow.CLIENTBOUND, ServerStatusS2CPacket.class);
        this.register(PacketFlow.SERVERBOUND, PingC2SPacket.class);
        this.register(PacketFlow.CLIENTBOUND, PingS2CPacket.class);
    }
}

