package net.minecraft.network;

public class class_260 implements class_250 {
    private byte[] field_814;
    private class_250 field_815;

    public class_260(class_250 var1, byte[] var2, int var3, int var4) {
        this.field_814 = new byte[var4];
        this.field_815 = var1;
        System.arraycopy(var2, var3, this.field_814, 0, var4);
    }

    public byte[] method_672() {
        return this.field_814;
    }

    public class_250 method_673() {
        return this.field_815;
    }
}

