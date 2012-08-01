package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class WorldEventPacket extends Packet {
    public int event;
    public int data;
    public int x;
    public int y;
    public int z;

    public WorldEventPacket() {
    }

    public WorldEventPacket(int var1, int var2, int var3, int var4, int var5) {
        this.event = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.data = var5;
    }

    @Override
    public void read(DataInputStream var1) {
        this.event = var1.readInt();
        this.x = var1.readInt();
        this.y = var1.readByte() & 255;
        this.z = var1.readInt();
        this.data = var1.readInt();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.event);
        var1.writeInt(this.x);
        var1.writeByte(this.y & 0xFF);
        var1.writeInt(this.z);
        var1.writeInt(this.data);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleWorldEvent(this);
    }

    @Override
    public int getSize() {
        return 20;
    }
}

