package net.minecraft.network.protocol.handshake;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientIntentionPacket implements Packet<ServerHandshakePacketListener> {
    private int protocolVersion;
    private String hostName;
    private int port;
    private ConnectionProtocol intention;

    public ClientIntentionPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientIntentionPacket(String hostName, int port, ConnectionProtocol intention) {
        this.protocolVersion = SharedConstants.getCurrentVersion().getProtocolVersion();
        this.hostName = hostName;
        this.port = port;
        this.intention = intention;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.protocolVersion = friendlyByteBuf.readVarInt();
        this.hostName = friendlyByteBuf.readUtf(255);
        this.port = friendlyByteBuf.readUnsignedShort();
        this.intention = ConnectionProtocol.getById(friendlyByteBuf.readVarInt());
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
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
}

