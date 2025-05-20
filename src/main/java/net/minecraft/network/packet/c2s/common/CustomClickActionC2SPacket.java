package net.minecraft.network.packet.c2s.common;

import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.listener.ServerCommonPacketListener;
import net.minecraft.network.packet.CommonPackets;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;
import net.minecraft.util.Identifier;

public record CustomClickActionC2SPacket(Identifier id, Optional<String> payload) implements Packet<ServerCommonPacketListener> {
    public static final PacketCodec<ByteBuf, CustomClickActionC2SPacket> CODEC = PacketCodec.tuple(
        Identifier.PACKET_CODEC,
        CustomClickActionC2SPacket::id,
        PacketCodecs.STRING.collect(PacketCodecs::optional),
        CustomClickActionC2SPacket::payload,
        CustomClickActionC2SPacket::new
    );

    @Override
    public PacketType<CustomClickActionC2SPacket> getPacketType() {
        return CommonPackets.CUSTOM_CLICK_ACTION;
    }

    public void apply(ServerCommonPacketListener serverCommonPacketListener) {
        serverCommonPacketListener.onCustomClickAction(this);
    }
}

