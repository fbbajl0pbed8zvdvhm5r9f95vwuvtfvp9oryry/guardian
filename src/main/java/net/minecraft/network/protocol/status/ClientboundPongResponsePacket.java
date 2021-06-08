package net.minecraft.network.protocol.status;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundPongResponsePacket implements Packet<ClientStatusPacketListener> {
    private final long time;

    public ClientboundPongResponsePacket(long time) {
        this.time = time;
    }

    public ClientboundPongResponsePacket(FriendlyByteBuf buffer) {
        this.time = buffer.readLong();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeLong(this.time);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientStatusPacketListener handler) {
        handler.handlePongResponse(this);
    }

    public long getTime() {
        return this.time;
    }
}

