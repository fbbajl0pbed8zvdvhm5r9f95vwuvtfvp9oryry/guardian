package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class MapUpdateS2CPacket extends Packet {
    public short item;
    public short id;
    public byte[] data;

    public MapUpdateS2CPacket() {
        this.affectsWorld = true;
    }

    public MapUpdateS2CPacket(short var1, short var2, byte[] var3) {
        this.affectsWorld = true;
        this.item = var1;
        this.id = var2;
        this.data = var3;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.item = var1.readShort();
        this.id = var1.readShort();
        this.data = new byte[var1.readUnsignedShort()];
        var1.readFully(this.data);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeShort(this.item);
        var1.writeShort(this.id);
        var1.writeShort(this.data.length);
        var1.write(this.data);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onMapUpdate(this);
    }

    @Override
    public int getSize() {
        return 4 + this.data.length;
    }
}

