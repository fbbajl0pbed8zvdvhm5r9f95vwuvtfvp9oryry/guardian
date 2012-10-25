package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.decoration.painting.Painting;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class PaintingSpawnS2CPacket extends Packet {
    public int id;
    public int x;
    public int y;
    public int z;
    public int rotation;
    public String motive;

    public PaintingSpawnS2CPacket() {
    }

    public PaintingSpawnS2CPacket(PaintingEntity var1) {
        this.id = var1.id;
        this.x = var1.field_5329;
        this.y = var1.field_5330;
        this.z = var1.field_5331;
        this.rotation = var1.field_5328;
        this.motive = var1.field_3380.motive;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.id = var1.readInt();
        this.motive = getString(var1, Painting.MAX_MOTIVE_LENGTH);
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.rotation = var1.readInt();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.id);
        putString(this.motive, var1);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeInt(this.rotation);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onPaintingSpawn(this);
    }

    @Override
    public int getSize() {
        return 24;
    }
}

