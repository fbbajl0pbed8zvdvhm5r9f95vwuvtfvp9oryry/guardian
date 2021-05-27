package net.minecraft;

import it.unimi.dsi.fastutil.ints.Int2DoubleMap;

public class class_5965$class_6398 {
    private final Int2DoubleMap field_33887;
    private final int field_33888;
    private final int field_33889;

    public class_5965$class_6398(int i, int j, Int2DoubleMap int2DoubleMap) {
        this.field_33888 = i;
        this.field_33889 = j;
        this.field_33887 = int2DoubleMap;
    }

    public double method_37176(int i) {
        return this.field_33887.get(i);
    }

    public int method_37175() {
        return this.field_33888;
    }

    public int method_37177() {
        return this.field_33889;
    }
}

