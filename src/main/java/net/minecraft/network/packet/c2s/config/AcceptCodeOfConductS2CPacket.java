package net.minecraft.network.packet.c2s.config;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.listener.ServerConfigurationPacketListener;
import net.minecraft.network.packet.ConfigPackets;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;

public record AcceptCodeOfConductS2CPacket() implements Packet<ServerConfigurationPacketListener> {
    public static final AcceptCodeOfConductS2CPacket INSTANCE = new AcceptCodeOfConductS2CPacket();
    public static final PacketCodec<ByteBuf, AcceptCodeOfConductS2CPacket> CODEC = PacketCodec.unit(INSTANCE);

    @Override
    public PacketType<AcceptCodeOfConductS2CPacket> getPacketType() {
        return ConfigPackets.ACCEPT_CODE_OF_CONDUCT;
    }

    public void apply(ServerConfigurationPacketListener serverConfigurationPacketListener) {
        serverConfigurationPacketListener.onAcceptCodeOfConduct(this);
    }
}

