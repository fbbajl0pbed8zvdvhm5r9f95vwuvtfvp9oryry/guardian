package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class OpenScreenS2CPacket extends Packet {
    public int syncId;
    public int type;
    public String customName;
    public int size;
    public boolean hasCustomName;

    public OpenScreenS2CPacket() {
    }

    public OpenScreenS2CPacket(int var1, int var2, String var3, int var4, boolean var5) {
        this.syncId = var1;
        this.type = var2;
        this.customName = var3;
        this.size = var4;
        this.hasCustomName = var5;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onOpenScreen(this);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.syncId = var1.readByte() & 255;
        this.type = var1.readByte() & 255;
        this.customName = getString(var1, 32);
        this.size = var1.readByte() & 255;
        this.hasCustomName = var1.readBoolean();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeByte(this.syncId & 0xFF);
        var1.writeByte(this.type & 0xFF);
        putString(this.customName, var1);
        var1.writeByte(this.size & 0xFF);
        var1.writeBoolean(this.hasCustomName);
    }

    @Override
    public int getSize() {
        return 4 + this.customName.length();
    }
}

