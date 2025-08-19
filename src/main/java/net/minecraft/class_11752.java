package net.minecraft;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.listener.ServerConfigurationPacketListener;
import net.minecraft.network.packet.ConfigPackets;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;

public record class_11752() implements Packet<ServerConfigurationPacketListener> {
    public static final class_11752 field_62060 = new class_11752();
    public static final PacketCodec<ByteBuf, class_11752> field_62061 = PacketCodec.unit(field_62060);

    @Override
    public PacketType<class_11752> getPacketType() {
        return ConfigPackets.ACCEPT_CODE_OF_CONDUCT;
    }

    public void apply(ServerConfigurationPacketListener serverConfigurationPacketListener) {
        serverConfigurationPacketListener.method_73259(this);
    }
}

