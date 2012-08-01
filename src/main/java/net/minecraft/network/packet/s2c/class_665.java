package net.minecraft.network.packet.s2c;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class class_665 extends Packet {
    public int entityId;
    public int field_2458;
    public int field_2459;
    public int field_2460;
    public int field_2461;

    public class_665() {
    }

    public class_665(Entity var1, int var2, int var3, int var4, int var5) {
        this.field_2461 = var2;
        this.field_2458 = var3;
        this.field_2459 = var4;
        this.field_2460 = var5;
        this.entityId = var1.id;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.entityId = var1.readInt();
        this.field_2461 = var1.readByte();
        this.field_2458 = var1.readInt();
        this.field_2459 = var1.readByte();
        this.field_2460 = var1.readInt();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.entityId);
        var1.writeByte(this.field_2461);
        var1.writeInt(this.field_2458);
        var1.writeByte(this.field_2459);
        var1.writeInt(this.field_2460);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.method_1873(this);
    }

    @Override
    public int getSize() {
        return 14;
    }
}

