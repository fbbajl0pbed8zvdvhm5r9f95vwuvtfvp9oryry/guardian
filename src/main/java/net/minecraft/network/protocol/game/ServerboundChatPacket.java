package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundChatPacket implements Packet<ServerGamePacketListener> {
    private static final int MAX_MESSAGE_LENGTH = 256;
    private final String message;

    public ServerboundChatPacket(String message) {
        if (message.length() > 256) {
            message = message.substring(0, 256);
        }

        this.message = message;
    }

    public ServerboundChatPacket(FriendlyByteBuf buffer) {
        this.message = buffer.readUtf(256);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.message);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleChat(this);
    }

    public String getMessage() {
        return this.message;
    }
}

