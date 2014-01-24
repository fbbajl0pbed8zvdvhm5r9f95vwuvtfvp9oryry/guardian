package net.minecraft.network;

import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.network.packet.c2s.login.KeyC2SPacket;
import net.minecraft.network.packet.s2c.login.HelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginFailS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;

enum NetworkProtocol__45163920 {
    NetworkProtocol__45163920(int var3) {
        this.registerS2C(0, LoginFailS2CPacket.class);
        this.registerS2C(1, HelloS2CPacket.class);
        this.registerS2C(2, LoginSuccessS2CPacket.class);
        this.registerC2S(0, HelloC2SPacket.class);
        this.registerC2S(1, KeyC2SPacket.class);
    }
}

