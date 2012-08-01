package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class BlockEventS2CPacket extends Packet {
    public int x;
    public int y;
    public int z;
    public int field_2666;
    public int field_2667;
    public int block;

    public BlockEventS2CPacket() {
    }

    public BlockEventS2CPacket(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.field_2666 = var5;
        this.field_2667 = var6;
        this.block = var4;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.x = var1.readInt();
        this.y = var1.readShort();
        this.z = var1.readInt();
        this.field_2666 = var1.read();
        this.field_2667 = var1.read();
        this.block = var1.readShort() & 4095;
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.x);
        var1.writeShort(this.y);
        var1.writeInt(this.z);
        var1.write(this.field_2666);
        var1.write(this.field_2667);
        var1.writeShort(this.block & 4095);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onBlockEvent(this);
    }

    @Override
    public int getSize() {
        return 14;
    }
}

