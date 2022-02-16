package net.minecraft;

import net.minecraft.world.gen.chunk.ChunkNoiseSampler;

class class_6568$class_6949 implements class_6568$class_6952 {
    final class_6910 field_36603;
    final double[] field_36604;

    class_6568$class_6949(ChunkNoiseSampler var1, class_6910 lvt2) {
        this.field_36602 = var1;
        this.field_36603 = lvt2;
        this.field_36604 = new double[var1.field_36590 * var1.field_36590 * var1.field_36591];
        var1.field_36581.add(this);
    }

    @Override
    public double method_40464(class_6910.class_6912 lvt1) {
        if (lvt1 != this.field_36602) {
            return this.field_36603.method_40464(lvt1);
        }

        if (!this.field_36602.field_36592) {
            throw new IllegalStateException("Trying to sample interpolator outside the interpolation loop");
        }

        int i = this.field_36602.field_36574;
        int j = this.field_36602.field_36575;
        int k = this.field_36602.field_36576;
        return i >= 0 && j >= 0 && k >= 0 && i < this.field_36602.field_36590 && j < this.field_36602.field_36591 && k < this.field_36602.field_36590
            ? this.field_36604[((this.field_36602.field_36591 - 1 - j) * this.field_36602.field_36590 + i) * this.field_36602.field_36590 + k]
            : this.field_36603.method_40464(lvt1);
    }

    @Override
    public void method_40470(double[] ds, class_6910.class_6911 lvt2) {
        lvt2.method_40478(ds, this);
    }

    @Override
    public class_6910 method_40538() {
        return this.field_36603;
    }
}

