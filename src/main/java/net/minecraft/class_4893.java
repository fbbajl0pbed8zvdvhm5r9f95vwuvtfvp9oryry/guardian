package net.minecraft;

import net.minecraft.network.NetworkSide;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.network.packet.s2c.login.LoginCompressionS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginDisconnectS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginHelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;

enum class_4893 {
    class_4893(int var3) {
        this.register(NetworkSide.CLIENTBOUND, LoginDisconnectS2CPacket.class);
        this.register(NetworkSide.CLIENTBOUND, LoginHelloS2CPacket.class);
        this.register(NetworkSide.CLIENTBOUND, LoginSuccessS2CPacket.class);
        this.register(NetworkSide.CLIENTBOUND, LoginCompressionS2CPacket.class);
        this.register(NetworkSide.SERVERBOUND, LoginHelloC2SPacket.class);
        this.register(NetworkSide.SERVERBOUND, LoginKeyC2SPacket.class);
    }
}

