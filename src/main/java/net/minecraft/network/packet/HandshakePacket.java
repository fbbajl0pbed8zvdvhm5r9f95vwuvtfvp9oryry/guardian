package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;

public class HandshakePacket extends Packet {
    private int version;
    private String username;
    private String address;
    private int port;

    public HandshakePacket() {
    }

    @Environment(EnvType.CLIENT)
    public HandshakePacket(int var1, String var2, String var3, int var4) {
        this.version = var1;
        this.username = var2;
        this.address = var3;
        this.port = var4;
    }

    @Override
    public void read(DataInputStream var1) {
        this.version = var1.readByte();
        this.username = readString(var1, 16);
        this.address = readString(var1, 255);
        this.port = var1.readInt();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.version);
        writeString(this.username, var1);
        writeString(this.address, var1);
        var1.writeInt(this.port);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleHandshake(this);
    }

    @Override
    public int getSize() {
        return 3 + 2 * this.username.length();
    }

    public int getVersion() {
        return this.version;
    }

    public String getUsername() {
        return this.username;
    }
}

