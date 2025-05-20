package net.minecraft.network.protocol.common;

import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.ResourceLocation;

public record ServerboundCustomClickActionPacket(ResourceLocation id, Optional<String> payload) implements Packet<ServerCommonPacketListener> {
    public static final StreamCodec<ByteBuf, ServerboundCustomClickActionPacket> STREAM_CODEC = StreamCodec.composite(
        ResourceLocation.STREAM_CODEC,
        ServerboundCustomClickActionPacket::id,
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs::optional),
        ServerboundCustomClickActionPacket::payload,
        ServerboundCustomClickActionPacket::new
    );

    @Override
    public PacketType<ServerboundCustomClickActionPacket> type() {
        return CommonPacketTypes.SERVERBOUND_CUSTOM_CLICK_ACTION;
    }

    public void handle(ServerCommonPacketListener serverCommonPacketListener) {
        serverCommonPacketListener.handleCustomClickAction(this);
    }
}

