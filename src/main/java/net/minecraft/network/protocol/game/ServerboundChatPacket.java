package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundChatPacket implements Packet<ServerGamePacketListener> {
    private String message;

    public ServerboundChatPacket() {
    }

    public ServerboundChatPacket(String message) {
        if (message.length() > 256) {
            message = message.substring(0, 256);
        }

        this.message = message;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.message = friendlyByteBuf.readUtf(256);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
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

