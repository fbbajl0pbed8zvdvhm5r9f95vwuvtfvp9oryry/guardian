package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_2458 {
    private final class_2459 field_10956;
    private int field_10957;
    private int field_10958;
    private final int field_10959;

    public class_2458(class_2459 var1, int var2, int var3) {
        this.field_10956 = var1;
        this.field_10957 = var2;
        this.field_10958 = var2;
        this.field_10959 = var3;
    }

    public void method_10071(int var1) {
        if (var1 < this.field_10957) {
            this.field_10957 = var1;
        } else if (var1 > this.field_10958) {
            this.field_10958 = var1;
        }
    }

    public class_2459 method_10070() {
        return this.field_10956;
    }

    public int method_10072() {
        return this.field_10957;
    }

    public int method_10073() {
        return this.field_10958;
    }

    public int method_10074() {
        return this.field_10959;
    }
}

