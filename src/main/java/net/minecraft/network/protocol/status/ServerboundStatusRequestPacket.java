package net.minecraft.network.protocol.status;

import java.io.IOException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundStatusRequestPacket implements Packet<ServerStatusPacketListener> {
    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerStatusPacketListener handler) {
        handler.handleStatusRequest(this);
    }
}

