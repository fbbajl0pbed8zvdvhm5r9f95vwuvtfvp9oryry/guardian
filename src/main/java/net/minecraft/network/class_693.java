package net.minecraft.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;

public class class_693 extends class_691 {
    public class_693() {
        this.rotate = true;
    }

    public class_693(int var1, byte var2, byte var3, byte var4, byte var5, byte var6) {
        super(var1);
        this.deltaX = var2;
        this.deltaY = var3;
        this.deltaZ = var4;
        this.yaw = var5;
        this.pitch = var6;
        this.rotate = true;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        super.readFrom(var1);
        this.deltaX = var1.readByte();
        this.deltaY = var1.readByte();
        this.deltaZ = var1.readByte();
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        super.writeTo(var1);
        var1.writeByte(this.deltaX);
        var1.writeByte(this.deltaY);
        var1.writeByte(this.deltaZ);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
    }

    @Override
    public int getSize() {
        return 9;
    }
}

