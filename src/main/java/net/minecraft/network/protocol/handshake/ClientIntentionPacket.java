package net.minecraft.network.protocol.handshake;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public record ClientIntentionPacket(int protocolVersion, String hostName, int port, ClientIntent intention) implements Packet<ServerHandshakePacketListener> {
    private static final int MAX_HOST_LENGTH = 255;

    /** @deprecated */
    @Deprecated
    public ClientIntentionPacket(int i, String string, int j, ClientIntent clientIntent) {
        this.protocolVersion = i;
        this.hostName = string;
        this.port = j;
        this.intention = clientIntent;
    }

    public ClientIntentionPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readVarInt(), friendlyByteBuf.readUtf(255), friendlyByteBuf.readUnsignedShort(), ClientIntent.byId(friendlyByteBuf.readVarInt()));
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeVarInt(this.protocolVersion);
        friendlyByteBuf.writeUtf(this.hostName);
        friendlyByteBuf.writeShort(this.port);
        friendlyByteBuf.writeVarInt(this.intention.id());
    }

    public void handle(ServerHandshakePacketListener serverHandshakePacketListener) {
        serverHandshakePacketListener.handleIntention(this);
    }

    public ConnectionProtocol nextProtocol() {
        return this.intention.protocol();
    }

    public int protocolVersion() {
        return this.protocolVersion;
    }

    public String hostName() {
        return this.hostName;
    }

    public int port() {
        return this.port;
    }

    public ClientIntent intention() {
        return this.intention;
    }
}

