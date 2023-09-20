package net.minecraft.network.protocol.status;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerPingPacketListener;

public class ServerboundPingRequestPacket implements Packet<ServerPingPacketListener> {
    private final long time;

    public ServerboundPingRequestPacket(long time) {
        this.time = time;
    }

    public ServerboundPingRequestPacket(FriendlyByteBuf buffer) {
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
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ServerPingPacketListener handler) {
        handler.handlePingRequest(this);
    }

    public long getTime() {
        return this.time;
    }
}

