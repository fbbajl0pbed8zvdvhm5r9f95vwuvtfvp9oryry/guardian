package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import org.jspecify.annotations.Nullable;

public class ClientboundStopSoundPacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundStopSoundPacket> STREAM_CODEC = Packet.codec(
        ClientboundStopSoundPacket::write, ClientboundStopSoundPacket::new
    );
    private static final int HAS_SOURCE = 1;
    private static final int HAS_SOUND = 2;
    private final @Nullable ResourceLocation name;
    private final @Nullable SoundSource source;

    public ClientboundStopSoundPacket(@Nullable ResourceLocation resourceLocation, @Nullable SoundSource soundSource) {
        this.name = resourceLocation;
        this.source = soundSource;
    }

    private ClientboundStopSoundPacket(FriendlyByteBuf friendlyByteBuf) {
        int i = friendlyByteBuf.readByte();
        if ((i & 1) > 0) {
            this.source = friendlyByteBuf.readEnum(SoundSource.class);
        } else {
            this.source = null;
        }

        if ((i & 2) > 0) {
            this.name = friendlyByteBuf.readResourceLocation();
        } else {
            this.name = null;
        }
    }

    private void write(FriendlyByteBuf friendlyByteBuf) {
        if (this.source != null) {
            if (this.name != null) {
                friendlyByteBuf.writeByte(3);
                friendlyByteBuf.writeEnum(this.source);
                friendlyByteBuf.writeResourceLocation(this.name);
            } else {
                friendlyByteBuf.writeByte(1);
                friendlyByteBuf.writeEnum(this.source);
            }
        } else if (this.name != null) {
            friendlyByteBuf.writeByte(2);
            friendlyByteBuf.writeResourceLocation(this.name);
        } else {
            friendlyByteBuf.writeByte(0);
        }
    }

    @Override
    public PacketType<ClientboundStopSoundPacket> type() {
        return GamePacketTypes.CLIENTBOUND_STOP_SOUND;
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleStopSoundEvent(this);
    }

    public @Nullable ResourceLocation getName() {
        return this.name;
    }

    public @Nullable SoundSource getSource() {
        return this.source;
    }
}

