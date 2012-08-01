package net.minecraft.structure;

class class_1275 {
    public Class field_4923;
    public final int field_4924;
    public int field_4925;
    public int field_4926;
    public boolean field_4927;

    public class_1275(Class var1, int var2, int var3, boolean var4) {
        this.field_4923 = var1;
        this.field_4924 = var2;
        this.field_4926 = var3;
        this.field_4927 = var4;
    }

    public class_1275(Class var1, int var2, int var3) {
        this(var1, var2, var3, false);
    }

    public boolean method_4079(int var1) {
        return this.field_4926 == 0 || this.field_4925 < this.field_4926;
    }

    public boolean method_4078() {
        return this.field_4926 == 0 || this.field_4925 < this.field_4926;
    }
}

