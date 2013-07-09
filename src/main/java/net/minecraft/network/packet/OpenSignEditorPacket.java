package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.PacketHandler;

public class OpenSignEditorPacket extends Packet {
    public int action;
    public int x;
    public int y;
    public int z;

    public OpenSignEditorPacket() {
    }

    public OpenSignEditorPacket(int var1, int var2, int var3, int var4) {
        this.action = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleOpenSignEditor(this);
    }

    @Override
    public void read(DataInput var1) {
        this.action = var1.readByte();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeByte(this.action);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
    }

    @Override
    public int getSize() {
        return 13;
    }
}

