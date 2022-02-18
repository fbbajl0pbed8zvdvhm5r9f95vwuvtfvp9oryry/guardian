package net.minecraft;

import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.noise.NoiseType;

class class_6568$class_6949 implements class_6916.class_7052, ChunkNoiseSampler.ParentedNoiseType {
    final NoiseType field_36603;
    final double[] field_36604;

    class_6568$class_6949(ChunkNoiseSampler var1, NoiseType noiseType) {
        this.field_36602 = var1;
        this.field_36603 = noiseType;
        this.field_36604 = new double[var1.horizontalBlockSize * var1.horizontalBlockSize * var1.verticalBlockSize];
        var1.field_36581.add(this);
    }

    @Override
    public double sample(NoiseType.NoisePos pos) {
        if (pos != this.field_36602) {
            return this.field_36603.sample(pos);
        }

        if (!this.field_36602.field_36592) {
            throw new IllegalStateException("Trying to sample interpolator outside the interpolation loop");
        }

        int i = this.field_36602.field_36574;
        int j = this.field_36602.field_36575;
        int k = this.field_36602.field_36576;
        return i >= 0
                && j >= 0
                && k >= 0
                && i < this.field_36602.horizontalBlockSize
                && j < this.field_36602.verticalBlockSize
                && k < this.field_36602.horizontalBlockSize
            ? this.field_36604[((this.field_36602.verticalBlockSize - 1 - j) * this.field_36602.horizontalBlockSize + i) * this.field_36602.horizontalBlockSize
                + k]
            : this.field_36603.sample(pos);
    }

    @Override
    public void method_40470(double[] ds, class_6910$class_6911 lvt2) {
        lvt2.method_40478(ds, this);
    }

    @Override
    public NoiseType wrapped() {
        return this.field_36603;
    }

    @Override
    public class_6916.class_6927.class_6928 type() {
        return class_6916.class_6927.class_6928.CACHE_ALL_IN_CELL;
    }
}

