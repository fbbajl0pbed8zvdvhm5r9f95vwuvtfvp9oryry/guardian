package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.decoration.PaintingEntity__Motive;
import net.minecraft.network.PacketHandler;

public class AddPaintingPacket extends Packet {
    public int id;
    public int x;
    public int y;
    public int z;
    public int facing;
    public String motive;

    public AddPaintingPacket() {
    }

    public AddPaintingPacket(PaintingEntity var1) {
        this.id = var1.networkId;
        this.x = var1.blockX;
        this.y = var1.blockY;
        this.z = var1.blockZ;
        this.facing = var1.dir;
        this.motive = var1.motive.name;
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.motive = readString(var1, PaintingEntity__Motive.SKULL_AND_ROSES_LENGTH);
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.facing = var1.readInt();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        writeString(this.motive, var1);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeInt(this.facing);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleAddPainting(this);
    }

    @Override
    public int getSize() {
        return 24;
    }
}

