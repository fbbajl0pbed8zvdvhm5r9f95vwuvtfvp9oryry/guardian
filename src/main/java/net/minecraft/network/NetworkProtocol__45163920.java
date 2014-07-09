package net.minecraft.network;

import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.network.packet.c2s.login.KeyC2SPacket;
import net.minecraft.network.packet.s2c.login.CompressionThresholdS2CPacket;
import net.minecraft.network.packet.s2c.login.HelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginFailS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;

enum NetworkProtocol__45163920 {
    NetworkProtocol__45163920(int var3) {
        this.register(PacketFlow.CLIENTBOUND, LoginFailS2CPacket.class);
        this.register(PacketFlow.CLIENTBOUND, HelloS2CPacket.class);
        this.register(PacketFlow.CLIENTBOUND, LoginSuccessS2CPacket.class);
        this.register(PacketFlow.CLIENTBOUND, CompressionThresholdS2CPacket.class);
        this.register(PacketFlow.SERVERBOUND, HelloC2SPacket.class);
        this.register(PacketFlow.SERVERBOUND, KeyC2SPacket.class);
    }
}

