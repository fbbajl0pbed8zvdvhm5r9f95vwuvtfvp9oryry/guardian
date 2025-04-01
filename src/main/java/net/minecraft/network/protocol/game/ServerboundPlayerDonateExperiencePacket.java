package net.minecraft.network.protocol.game;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ServerboundPlayerDonateExperiencePacket() implements Packet<ServerGamePacketListener> {
    public static final ServerboundPlayerDonateExperiencePacket INSTANCE = new ServerboundPlayerDonateExperiencePacket();
    public static final StreamCodec<ByteBuf, ServerboundPlayerDonateExperiencePacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public PacketType<ServerboundPlayerDonateExperiencePacket> type() {
        return GamePacketTypes.SERVERBOUND_PLAYER_DONATE_EXPERIENCE;
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handlePlayerDonateExperience(this);
    }
}

