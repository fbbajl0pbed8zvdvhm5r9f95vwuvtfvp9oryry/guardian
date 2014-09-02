package net.minecraft;

import net.minecraft.util.math.Direction;

class class_2283 {
    int field_10211;
    class_2283[] field_10212 = new class_2283[6];
    boolean[] field_10213 = new boolean[6];
    boolean field_10214;
    boolean field_10215;
    int field_10216;

    public class_2283(int var1) {
        this.field_10211 = var1;
    }

    public void method_9261(Direction var1, class_2283 var2) {
        this.field_10212[var1.getId()] = var2;
        var2.field_10212[var1.getOpposite().getId()] = this;
    }

    public void method_9259() {
        for (int var1 = 0; var1 < 6; var1++) {
            this.field_10213[var1] = this.field_10212[var1] != null;
        }
    }

    public boolean method_9260(int var1) {
        if (this.field_10215) {
            return true;
        }

        this.field_10216 = var1;

        for (int var2 = 0; var2 < 6; var2++) {
            if (this.field_10212[var2] != null
                && this.field_10213[var2]
                && this.field_10212[var2].field_10216 != var1
                && this.field_10212[var2].method_9260(var1)) {
                return true;
            }
        }

        return false;
    }

    public boolean method_9262() {
        return this.field_10211 >= 75;
    }

    public int method_9263() {
        int var1 = 0;

        for (int var2 = 0; var2 < 6; var2++) {
            if (this.field_10213[var2]) {
                var1++;
            }
        }

        return var1;
    }
}

