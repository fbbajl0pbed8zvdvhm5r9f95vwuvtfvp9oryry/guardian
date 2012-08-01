package net.minecraft.network.packet.c2s;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class HelloC2SPacket extends Packet {
    private int protocol;
    private String username;
    private String field_2423;
    private int field_2424;

    public HelloC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public HelloC2SPacket(int var1, String var2, String var3, int var4) {
        this.protocol = var1;
        this.username = var2;
        this.field_2423 = var3;
        this.field_2424 = var4;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.protocol = var1.readByte();
        this.username = getString(var1, 16);
        this.field_2423 = getString(var1, 255);
        this.field_2424 = var1.readInt();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeByte(this.protocol);
        putString(this.username, var1);
        putString(this.field_2423, var1);
        var1.writeInt(this.field_2424);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onHello(this);
    }

    @Override
    public int getSize() {
        return 3 + 2 * this.username.length();
    }

    public int getProtocol() {
        return this.protocol;
    }

    public String getUsername() {
        return this.username;
    }
}

