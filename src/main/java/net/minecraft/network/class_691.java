package net.minecraft.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.listener.PacketListener;

public class class_691 extends Packet {
    public int id;
    public byte deltaX;
    public byte deltaY;
    public byte deltaZ;
    public byte yaw;
    public byte pitch;
    public boolean rotate = false;

    public class_691() {
    }

    public class_691(int var1) {
        this.id = var1;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.id = var1.readInt();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.id);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntity(this);
    }

    @Override
    public int getSize() {
        return 4;
    }

    @Override
    public String toString() {
        return "Entity_" + super.toString();
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        class_691 var2 = (class_691)var1;
        return var2.id == this.id;
    }
}

