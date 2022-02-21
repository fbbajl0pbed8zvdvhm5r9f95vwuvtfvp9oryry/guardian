package net.minecraft;

import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.densityfunction.DensityFunction;
import net.minecraft.world.gen.densityfunction.DensityFunctionTypes;

class class_6568$class_6948 implements DensityFunctionTypes.Wrapper, ChunkNoiseSampler.ParentedNoiseType {
    private final DensityFunction field_36599;
    private long field_36600 = ChunkPos.MARKER;
    private double field_36601;

    class_6568$class_6948(DensityFunction densityFunction) {
        this.field_36599 = densityFunction;
    }

    @Override
    public double sample(DensityFunction.NoisePos pos) {
        int i = pos.blockX();
        int j = pos.blockZ();
        long l = ChunkPos.toLong(i, j);
        if (this.field_36600 == l) {
            return this.field_36601;
        }

        this.field_36600 = l;
        double d = this.field_36599.sample(pos);
        this.field_36601 = d;
        return d;
    }

    @Override
    public void method_40470(double[] ds, class_6910$class_6911 lvt2) {
        this.field_36599.method_40470(ds, lvt2);
    }

    @Override
    public DensityFunction wrapped() {
        return this.field_36599;
    }

    @Override
    public DensityFunctionTypes.class_6927.Type type() {
        return DensityFunctionTypes.class_6927.Type.CACHE2D;
    }
}

