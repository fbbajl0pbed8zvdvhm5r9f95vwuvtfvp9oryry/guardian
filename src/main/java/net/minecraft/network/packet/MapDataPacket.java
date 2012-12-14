package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class MapDataPacket extends Packet {
    public short type;
    public short id;
    public byte[] data;

    public MapDataPacket() {
        this.shouldDelay = true;
    }

    public MapDataPacket(short var1, short var2, byte[] var3) {
        this.shouldDelay = true;
        this.type = var1;
        this.id = var2;
        this.data = var3;
    }

    @Override
    public void read(DataInputStream var1) {
        this.type = var1.readShort();
        this.id = var1.readShort();
        this.data = new byte[var1.readUnsignedShort()];
        var1.readFully(this.data);
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeShort(this.type);
        var1.writeShort(this.id);
        var1.writeShort(this.data.length);
        var1.write(this.data);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleMapData(this);
    }

    @Override
    public int getSize() {
        return 4 + this.data.length;
    }
}

