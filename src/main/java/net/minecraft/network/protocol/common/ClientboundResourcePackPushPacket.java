package net.minecraft.network.protocol.common;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

public record ClientboundResourcePackPushPacket(UUID id, String url, String hash, boolean required, @Nullable Component prompt)
    implements Packet<ClientCommonPacketListener> {
    public static final int MAX_HASH_LENGTH = 40;

    public ClientboundResourcePackPushPacket {
        if (hash.length() > 40) {
            throw new IllegalArgumentException("Hash is too long (max 40, was " + hash.length() + ")");
        }
    }

    public ClientboundResourcePackPushPacket(FriendlyByteBuf buffer) {
        this(buffer.readUUID(), buffer.readUtf(), buffer.readUtf(40), buffer.readBoolean(), buffer.readNullable(FriendlyByteBuf::readComponentTrusted));
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(this.id);
        buffer.writeUtf(this.url);
        buffer.writeUtf(this.hash);
        buffer.writeBoolean(this.required);
        buffer.writeNullable(this.prompt, FriendlyByteBuf::writeComponent);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientCommonPacketListener handler) {
        handler.handleResourcePackPush(this);
    }
}

