package net.minecraft.network.protocol.handshake;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public record ClientIntentionPacket(int protocolVersion, String hostName, int port, ClientIntent intention) implements Packet<ServerHandshakePacketListener> {
    private static final int MAX_HOST_LENGTH = 255;

    @Deprecated
    public ClientIntentionPacket {
    }

    public ClientIntentionPacket(FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), buffer.readUtf(255), buffer.readUnsignedShort(), ClientIntent.byId(buffer.readVarInt()));
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.protocolVersion);
        buffer.writeUtf(this.hostName);
        buffer.writeShort(this.port);
        buffer.writeVarInt(this.intention.id());
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerHandshakePacketListener handler) {
        handler.handleIntention(this);
    }

    @Override
    public ConnectionProtocol nextProtocol() {
        return this.intention.protocol();
    }
}

