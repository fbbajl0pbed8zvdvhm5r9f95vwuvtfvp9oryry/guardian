package net.minecraft;

import java.util.EnumSet;
import java.util.Set;

public enum class_2571 {
    X(0),
    Y(1),
    Z(2),
    Y_ROT(3),
    X_ROT(4);

    private int field_11588;

    class_2571(int var3) {
        this.field_11588 = var3;
    }

    private int method_10626() {
        return 1 << this.field_11588;
    }

    private boolean method_10629(int var1) {
        return (var1 & this.method_10626()) == this.method_10626();
    }

    public static Set method_10627(int var0) {
        EnumSet var1 = EnumSet.noneOf(class_2571.class);

        for (class_2571 var5 : values()) {
            if (var5.method_10629(var0)) {
                var1.add(var5);
            }
        }

        return var1;
    }

    public static int method_10628(Set var0) {
        int var1 = 0;

        for (class_2571 var3 : var0) {
            var1 |= var3.method_10626();
        }

        return var1;
    }
}

