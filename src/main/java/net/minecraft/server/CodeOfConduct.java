package net.minecraft.server;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.listener.ClientConfigurationPacketListener;
import net.minecraft.network.packet.ConfigPackets;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;

public record CodeOfConduct(String codeOfConduct) implements Packet<ClientConfigurationPacketListener> {
    public static final PacketCodec<ByteBuf, CodeOfConduct> CODEC = PacketCodec.tuple(PacketCodecs.STRING, CodeOfConduct::codeOfConduct, CodeOfConduct::new);

    @Override
    public PacketType<CodeOfConduct> getPacketType() {
        return ConfigPackets.CODE_OF_CONDUCT;
    }

    public void apply(ClientConfigurationPacketListener clientConfigurationPacketListener) {
        clientConfigurationPacketListener.onCodeOfConduct(this);
    }
}

