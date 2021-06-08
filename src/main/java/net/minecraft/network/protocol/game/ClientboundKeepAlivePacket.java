package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundKeepAlivePacket implements Packet<ClientGamePacketListener> {
    private final long id;

    public ClientboundKeepAlivePacket(long id) {
        this.id = id;
    }

    public ClientboundKeepAlivePacket(FriendlyByteBuf buffer) {
        this.id = buffer.readLong();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeLong(this.id);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleKeepAlive(this);
    }

    public long getId() {
        return this.id;
    }
}

