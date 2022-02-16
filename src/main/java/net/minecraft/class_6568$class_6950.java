package net.minecraft;

import javax.annotation.Nullable;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;

class class_6568$class_6950 implements class_6568$class_6952 {
    private final class_6910 field_36606;
    private long field_36607;
    private long field_36608;
    private double field_36609;
    @Nullable
    private double[] field_36610;

    class_6568$class_6950(ChunkNoiseSampler var1, class_6910 lvt2) {
        this.field_36605 = var1;
        this.field_36606 = lvt2;
    }

    @Override
    public double method_40464(class_6910.class_6912 lvt1) {
        if (lvt1 != this.field_36605) {
            return this.field_36606.method_40464(lvt1);
        }

        if (this.field_36610 != null && this.field_36608 == this.field_36605.field_36578) {
            return this.field_36610[this.field_36605.field_36579];
        }

        if (this.field_36607 == this.field_36605.field_36577) {
            return this.field_36609;
        }

        this.field_36607 = this.field_36605.field_36577;
        double d = this.field_36606.method_40464(lvt1);
        this.field_36609 = d;
        return d;
    }

    @Override
    public void method_40470(double[] ds, class_6910.class_6911 lvt2) {
        if (this.field_36610 != null && this.field_36608 == this.field_36605.field_36578) {
            System.arraycopy(this.field_36610, 0, ds, 0, ds.length);
        } else {
            this.method_40538().method_40470(ds, lvt2);
            if (this.field_36610 != null && this.field_36610.length == ds.length) {
                System.arraycopy(ds, 0, this.field_36610, 0, ds.length);
            } else {
                this.field_36610 = (double[])ds.clone();
            }

            this.field_36608 = this.field_36605.field_36578;
        }
    }

    @Override
    public class_6910 method_40538() {
        return this.field_36606;
    }
}

