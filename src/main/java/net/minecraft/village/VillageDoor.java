package net.minecraft.village;

public class VillageDoor {
    public final int field_3661;
    public final int field_3662;
    public final int field_3663;
    public final int field_3664;
    public final int field_3665;
    public int field_3666;
    public boolean field_3667 = false;
    private int field_3668 = 0;

    public VillageDoor(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.field_3661 = var1;
        this.field_3662 = var2;
        this.field_3663 = var3;
        this.field_3664 = var4;
        this.field_3665 = var5;
        this.field_3666 = var6;
    }

    public int method_2806(int var1, int var2, int var3) {
        int var4 = var1 - this.field_3661;
        int var5 = var2 - this.field_3662;
        int var6 = var3 - this.field_3663;
        return var4 * var4 + var5 * var5 + var6 * var6;
    }

    public int method_2808(int var1, int var2, int var3) {
        int var4 = var1 - this.field_3661 - this.field_3664;
        int var5 = var2 - this.field_3662;
        int var6 = var3 - this.field_3663 - this.field_3665;
        return var4 * var4 + var5 * var5 + var6 * var6;
    }

    public int method_2803() {
        return this.field_3661 + this.field_3664;
    }

    public int method_2805() {
        return this.field_3662;
    }

    public int method_2807() {
        return this.field_3663 + this.field_3665;
    }

    public boolean method_2804(int var1, int var2) {
        int var3 = var1 - this.field_3661;
        int var4 = var2 - this.field_3663;
        return var3 * this.field_3664 + var4 * this.field_3665 >= 0;
    }

    public void method_2809() {
        this.field_3668 = 0;
    }

    public void method_2810() {
        this.field_3668++;
    }

    public int method_2811() {
        return this.field_3668;
    }
}

