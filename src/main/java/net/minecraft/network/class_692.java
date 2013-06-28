package net.minecraft.network;

import java.io.DataInput;
import java.io.DataOutput;

public class class_692 extends class_691 {
    public class_692() {
    }

    public class_692(int var1, byte var2, byte var3, byte var4) {
        super(var1);
        this.deltaX = var2;
        this.deltaY = var3;
        this.deltaZ = var4;
    }

    @Override
    public void read(DataInput var1) {
        super.read(var1);
        this.deltaX = var1.readByte();
        this.deltaY = var1.readByte();
        this.deltaZ = var1.readByte();
    }

    @Override
    public void write(DataOutput var1) {
        super.write(var1);
        var1.writeByte(this.deltaX);
        var1.writeByte(this.deltaY);
        var1.writeByte(this.deltaZ);
    }

    @Override
    public int getSize() {
        return 7;
    }
}

