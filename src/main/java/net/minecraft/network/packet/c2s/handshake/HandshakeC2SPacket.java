package net.minecraft.network.packet.c2s.handshake;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerHandshakePacketHandler;

public class HandshakeC2SPacket extends Packet {
    private int version;
    private String address;
    private int port;
    private NetworkProtocol username;

    public HandshakeC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public HandshakeC2SPacket(int var1, String var2, int var3, NetworkProtocol var4) {
        this.version = var1;
        this.address = var2;
        this.port = var3;
        this.username = var4;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.version = var1.readVarInt();
        this.address = var1.readString(255);
        this.port = var1.readUnsignedShort();
        this.username = NetworkProtocol.byId(var1.readVarInt());
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.version);
        var1.writeString(this.address);
        var1.writeShort(this.port);
        var1.writeVarInt(this.username.getId());
    }

    public void handle(ServerHandshakePacketHandler var1) {
        var1.handleHandshake(this);
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }

    public NetworkProtocol getUsername() {
        return this.username;
    }

    public int getVersion() {
        return this.version;
    }
}

