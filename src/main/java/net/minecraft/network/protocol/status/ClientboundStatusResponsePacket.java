package net.minecraft.network.protocol.status;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public record ClientboundStatusResponsePacket(ServerStatus status) implements Packet<ClientStatusPacketListener> {
    public ClientboundStatusResponsePacket(FriendlyByteBuf buffer) {
        this(buffer.readJsonWithCodec(ServerStatus.CODEC));
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeJsonWithCodec(ServerStatus.CODEC, this.status);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientStatusPacketListener handler) {
        handler.handleStatusResponse(this);
    }
}

