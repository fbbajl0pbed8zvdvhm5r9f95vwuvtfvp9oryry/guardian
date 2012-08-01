package net.minecraft.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.listener.PacketListener;

public class class_654 extends Packet {
    public int field_2428;
    public short field_2429;
    public boolean field_2430;

    public class_654() {
    }

    public class_654(int var1, short var2, boolean var3) {
        this.field_2428 = var1;
        this.field_2429 = var2;
        this.field_2430 = var3;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.method_1863(this);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.field_2428 = var1.readByte();
        this.field_2429 = var1.readShort();
        this.field_2430 = var1.readByte() != 0;
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeByte(this.field_2428);
        var1.writeShort(this.field_2429);
        var1.writeByte(this.field_2430 ? 1 : 0);
    }

    @Override
    public int getSize() {
        return 4;
    }
}

