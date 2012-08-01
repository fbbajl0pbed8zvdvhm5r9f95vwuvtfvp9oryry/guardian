package net.minecraft.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;

public class class_694 extends class_691 {
    public class_694() {
        this.rotate = true;
    }

    public class_694(int var1, byte var2, byte var3) {
        super(var1);
        this.yaw = var2;
        this.pitch = var3;
        this.rotate = true;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        super.readFrom(var1);
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        super.writeTo(var1);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
    }

    @Override
    public int getSize() {
        return 6;
    }
}

