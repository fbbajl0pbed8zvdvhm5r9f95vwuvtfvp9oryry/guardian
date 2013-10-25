package net.minecraft.network.state;

import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.network.packet.s2c.login.LoginDisconnectS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginHelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;

enum LoginState {
    LoginState(int var3) {
        this.registerServerToClient(0, LoginDisconnectS2CPacket.class);
        this.registerServerToClient(1, LoginHelloS2CPacket.class);
        this.registerServerToClient(2, LoginSuccessS2CPacket.class);
        this.registerClientToServer(0, LoginHelloC2SPacket.class);
        this.registerClientToServer(1, LoginKeyC2SPacket.class);
    }
}

