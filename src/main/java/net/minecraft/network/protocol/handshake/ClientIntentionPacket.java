package net.minecraft.network.protocol.handshake;

import net.minecraft.SharedConstants;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientIntentionPacket implements Packet<ServerHandshakePacketListener> {
    private static final int MAX_HOST_LENGTH = 255;
    private final int protocolVersion;
    private final String hostName;
    private final int port;
    private final ConnectionProtocol intention;

    public ClientIntentionPacket(String hostName, int port, ConnectionProtocol intention) {
        this.protocolVersion = SharedConstants.getCurrentVersion().getProtocolVersion();
        this.hostName = hostName;
        this.port = port;
        this.intention = intention;
    }

    public ClientIntentionPacket(FriendlyByteBuf buffer) {
        this.protocolVersion = buffer.readVarInt();
        this.hostName = buffer.readUtf(255);
        this.port = buffer.readUnsignedShort();
        this.intention = ConnectionProtocol.getById(buffer.readVarInt());
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.protocolVersion);
        buffer.writeUtf(this.hostName);
        buffer.writeShort(this.port);
        buffer.writeVarInt(this.intention.getId());
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerHandshakePacketListener handler) {
        handler.handleIntention(this);
    }

    public ConnectionProtocol getIntention() {
        return this.intention;
    }

    public int getProtocolVersion() {
        return this.protocolVersion;
    }

    public String getHostName() {
        return this.hostName;
    }

    public int getPort() {
        return this.port;
    }
}

