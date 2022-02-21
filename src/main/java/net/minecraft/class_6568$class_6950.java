package net.minecraft;

import javax.annotation.Nullable;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.densityfunction.DensityFunction;
import net.minecraft.world.gen.densityfunction.DensityFunctionTypes;

class class_6568$class_6950 implements DensityFunctionTypes.Wrapper, ChunkNoiseSampler.ParentedNoiseType {
    private final DensityFunction field_36606;
    private long field_36607;
    private long field_36608;
    private double field_36609;
    @Nullable
    private double[] field_36610;

    class_6568$class_6950(ChunkNoiseSampler var1, DensityFunction densityFunction) {
        this.field_36605 = var1;
        this.field_36606 = densityFunction;
    }

    @Override
    public double sample(DensityFunction.NoisePos pos) {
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
    public DensityFunction wrapped() {
        return this.field_36606;
    }

    @Override
    public DensityFunctionTypes.class_6927.Type type() {
        return DensityFunctionTypes.class_6927.Type.CACHE_ONCE;
    }
}

