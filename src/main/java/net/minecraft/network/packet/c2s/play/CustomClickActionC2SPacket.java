package net.minecraft.network.packet.c2s.play;

import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;
import net.minecraft.network.packet.PlayPackets;
import net.minecraft.util.Identifier;

public record CustomClickActionC2SPacket(Identifier id, Optional<String> payload) implements Packet<ServerPlayPacketListener> {
    public static final PacketCodec<ByteBuf, CustomClickActionC2SPacket> CODEC = PacketCodec.tuple(
        Identifier.PACKET_CODEC,
        CustomClickActionC2SPacket::id,
        PacketCodecs.STRING.collect(PacketCodecs::optional),
        CustomClickActionC2SPacket::payload,
        CustomClickActionC2SPacket::new
    );

    @Override
    public PacketType<CustomClickActionC2SPacket> getPacketType() {
        return PlayPackets.CUSTOM_CLICK_ACTION;
    }

    public void apply(ServerPlayPacketListener serverPlayPacketListener) {
        serverPlayPacketListener.onCustomClickAction(this);
    }
}

