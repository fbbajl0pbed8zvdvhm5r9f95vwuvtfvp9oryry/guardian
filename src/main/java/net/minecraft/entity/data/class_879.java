package net.minecraft.entity.data;

public class class_879 {
    private final int field_3423;
    private final int field_3424;
    private Object field_3425;
    private boolean field_3426;

    public class_879(int var1, int var2, Object var3) {
        this.field_3424 = var2;
        this.field_3425 = var3;
        this.field_3423 = var1;
        this.field_3426 = true;
    }

    public int method_2707() {
        return this.field_3424;
    }

    public void method_2708(Object var1) {
        this.field_3425 = var1;
    }

    public Object method_2710() {
        return this.field_3425;
    }

    public int method_2711() {
        return this.field_3423;
    }

    public boolean method_2712() {
        return this.field_3426;
    }

    public void method_2709(boolean var1) {
        this.field_3426 = var1;
    }
}

