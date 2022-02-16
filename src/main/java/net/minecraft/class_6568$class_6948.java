package net.minecraft;

import net.minecraft.util.math.ChunkPos;

class class_6568$class_6948 implements class_6568$class_6952 {
    private final class_6910 field_36599;
    private long field_36600 = ChunkPos.MARKER;
    private double field_36601;

    class_6568$class_6948(class_6910 lvt1) {
        this.field_36599 = lvt1;
    }

    @Override
    public double method_40464(class_6910.class_6912 lvt1) {
        int i = lvt1.blockX();
        int j = lvt1.blockZ();
        long l = ChunkPos.toLong(i, j);
        if (this.field_36600 == l) {
            return this.field_36601;
        }

        this.field_36600 = l;
        double d = this.field_36599.method_40464(lvt1);
        this.field_36601 = d;
        return d;
    }

    @Override
    public void method_40470(double[] ds, class_6910.class_6911 lvt2) {
        this.field_36599.method_40470(ds, lvt2);
    }

    @Override
    public class_6910 method_40538() {
        return this.field_36599;
    }
}

