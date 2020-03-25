package net.minecraft;

import java.util.Arrays;
import net.minecraft.client.util.math.Matrix3f;
import net.minecraft.util.Util;

public enum class_4998 {
    field_23362(0, 1, 2),
    field_23363(1, 0, 2),
    field_23364(0, 2, 1),
    field_23365(1, 2, 0),
    field_23366(2, 0, 1),
    field_23367(2, 1, 0);

    private final int[] field_23368;
    private final Matrix3f field_23369;
    private static final class_4998[][] field_23370 = Util.make(new class_4998[values().length][values().length], enums -> {
        for (class_4998 enum_ : values()) {
            for (class_4998 enum_2 : values()) {
                int[] is = new int[3];

                for (int i = 0; i < 3; i++) {
                    is[i] = enum_.field_23368[enum_2.field_23368[i]];
                }

                class_4998 enum_3 = Arrays.stream(values()).filter(enum_x -> Arrays.equals(enum_x.field_23368, is)).findFirst().get();
                enums[enum_.ordinal()][enum_2.ordinal()] = enum_3;
            }
        }
    });

    class_4998(int i, int j, int k) {
        this.field_23368 = new int[]{i, j, k};
        this.field_23369 = new Matrix3f();
        this.field_23369.method_26288(0, this.method_26417(0), 1.0F);
        this.field_23369.method_26288(1, this.method_26417(1), 1.0F);
        this.field_23369.method_26288(2, this.method_26417(2), 1.0F);
    }

    public class_4998 method_26418(class_4998 enum_) {
        return field_23370[this.ordinal()][enum_.ordinal()];
    }

    public int method_26417(int i) {
        return this.field_23368[i];
    }

    public Matrix3f method_26416() {
        return this.field_23369;
    }
}

