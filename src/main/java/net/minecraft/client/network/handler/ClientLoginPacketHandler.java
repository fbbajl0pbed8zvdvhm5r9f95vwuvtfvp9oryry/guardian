package net.minecraft.client.network.handler;

import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.s2c.login.CompressionThresholdS2CPacket;
import net.minecraft.network.packet.s2c.login.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.login.HelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginFailS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;

public interface ClientLoginPacketHandler extends PacketHandler {
    void handleHello(HelloS2CPacket helloS2CPacket);

    void handleLoginSuccess(LoginSuccessS2CPacket loginSuccessS2CPacket);

    void handleLoginFail(LoginFailS2CPacket loginFailS2CPacket);

    void handleCompressionThreshold(CompressionThresholdS2CPacket compressionThresholdS2CPacket);

    void handleCustomPayload(CustomPayloadS2CPacket customPayloadS2CPacket);
}

