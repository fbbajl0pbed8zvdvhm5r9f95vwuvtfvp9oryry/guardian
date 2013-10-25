package net.minecraft.network.packet.c2s.handshake;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.NetworkState;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerHandshakePacketListener;
import net.minecraft.util.PacketByteBuf;

public class HandshakeC2SPacket extends Packet {
    private int protocolVersion;
    private String address;
    private int port;
    private NetworkState state;

    public HandshakeC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public HandshakeC2SPacket(int var1, String var2, int var3, NetworkState var4) {
        this.protocolVersion = var1;
        this.address = var2;
        this.port = var3;
        this.state = var4;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.protocolVersion = var1.readVarInt();
        this.address = var1.readString(255);
        this.port = var1.readUnsignedShort();
        this.state = NetworkState.byId(var1.readVarInt());
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.protocolVersion);
        var1.method_7423(this.address);
        var1.writeShort(this.port);
        var1.writeVarInt(this.state.getId());
    }

    public void apply(ServerHandshakePacketListener var1) {
        var1.onHandshake(this);
    }

    @Override
    public boolean method_7533() {
        return true;
    }

    public NetworkState getIntendedState() {
        return this.state;
    }

    public int getProtocolVersion() {
        return this.protocolVersion;
    }
}

