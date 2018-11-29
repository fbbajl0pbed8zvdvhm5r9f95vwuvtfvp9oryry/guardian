package net.minecraft.network.packet.c2s.handshake;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerHandshakePacketHandler;

public class HandshakeC2SPacket implements Packet<ServerHandshakePacketHandler> {
    private int version;
    private String address;
    private int port;
    private NetworkProtocol username;

    public HandshakeC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public HandshakeC2SPacket(String string, int i, NetworkProtocol networkProtocol) {
        this.version = SharedConstants.m_66841122().getProtocolVersion();
        this.address = string;
        this.port = i;
        this.username = networkProtocol;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.version = packetByteBuf.readVarInt();
        this.address = packetByteBuf.readString(255);
        this.port = packetByteBuf.readUnsignedShort();
        this.username = NetworkProtocol.byId(packetByteBuf.readVarInt());
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.version);
        packetByteBuf.writeString(this.address);
        packetByteBuf.writeShort(this.port);
        packetByteBuf.writeVarInt(this.username.getId());
    }

    public void handle(ServerHandshakePacketHandler serverHandshakePacketHandler) {
        serverHandshakePacketHandler.handleHandshake(this);
    }

    public NetworkProtocol getUsername() {
        return this.username;
    }

    public int getVersion() {
        return this.version;
    }
}

