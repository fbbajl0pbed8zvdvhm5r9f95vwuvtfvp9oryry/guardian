package net.minecraft;

import javax.annotation.Nullable;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.noise.NoiseType;

class class_6568$class_6950 implements class_6916.class_7052, ChunkNoiseSampler.ParentedNoiseType {
    private final NoiseType field_36606;
    private long field_36607;
    private long field_36608;
    private double field_36609;
    @Nullable
    private double[] field_36610;

    class_6568$class_6950(ChunkNoiseSampler var1, NoiseType noiseType) {
        this.field_36605 = var1;
        this.field_36606 = noiseType;
    }

    @Override
    public double sample(NoiseType.NoisePos pos) {
        if (pos != this.field_36605) {
            return this.field_36606.sample(pos);
        }

        if (this.field_36610 != null && this.field_36608 == this.field_36605.field_36578) {
            return this.field_36610[this.field_36605.field_36579];
        }

        if (this.field_36607 == this.field_36605.field_36577) {
            return this.field_36609;
        }

        this.field_36607 = this.field_36605.field_36577;
        double d = this.field_36606.sample(pos);
        this.field_36609 = d;
        return d;
    }

    @Override
    public void method_40470(double[] ds, class_6910$class_6911 lvt2) {
        if (this.field_36610 != null && this.field_36608 == this.field_36605.field_36578) {
            System.arraycopy(this.field_36610, 0, ds, 0, ds.length);
        } else {
            this.wrapped().method_40470(ds, lvt2);
            if (this.field_36610 != null && this.field_36610.length == ds.length) {
                System.arraycopy(ds, 0, this.field_36610, 0, ds.length);
            } else {
                this.field_36610 = (double[])ds.clone();
            }

            this.field_36608 = this.field_36605.field_36578;
        }
    }

    @Override
    public NoiseType wrapped() {
        return this.field_36606;
    }

    @Override
    public class_6916.class_6927.class_6928 type() {
        return class_6916.class_6927.class_6928.CACHE_ONCE;
    }
}

