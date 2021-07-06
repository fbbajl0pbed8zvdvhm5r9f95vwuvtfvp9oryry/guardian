package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundPongPacket implements Packet<ServerGamePacketListener> {
    private final int id;

    public ServerboundPongPacket(int id) {
        this.id = id;
    }

    public ServerboundPongPacket(FriendlyByteBuf buffer) {
        this.id = buffer.readInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeInt(this.id);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handlePong(this);
    }

    public int getId() {
        return this.id;
    }
}

