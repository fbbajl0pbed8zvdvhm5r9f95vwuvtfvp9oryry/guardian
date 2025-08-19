package net.minecraft;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.listener.ClientConfigurationPacketListener;
import net.minecraft.network.packet.ConfigPackets;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;

public record class_11751(String codeOfConduct) implements Packet<ClientConfigurationPacketListener> {
    public static final PacketCodec<ByteBuf, class_11751> field_62057 = PacketCodec.tuple(PacketCodecs.STRING, class_11751::codeOfConduct, class_11751::new);

    @Override
    public PacketType<class_11751> getPacketType() {
        return ConfigPackets.CODE_OF_CONDUCT;
    }

    public void apply(ClientConfigurationPacketListener clientConfigurationPacketListener) {
        clientConfigurationPacketListener.method_73257(this);
    }
}

