package net.minecraft.network;

public class class_259 implements class_250 {
    private byte[] field_813;

    public class_259(byte[] var1) {
        this(var1, 0, var1.length);
    }

    public class_259(byte[] var1, int var2, int var3) {
        this.field_813 = new byte[var3];
        System.arraycopy(var1, var2, this.field_813, 0, var3);
    }

    public byte[] method_671() {
        return this.field_813;
    }
}

