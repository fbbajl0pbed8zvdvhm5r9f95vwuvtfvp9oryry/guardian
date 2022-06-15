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
    public void applyEach(double[] densities, DensityFunction.EachApplier applier) {
        this.field_36599.applyEach(densities, applier);
    }

    @Override
    public DensityFunction wrapped() {
        return this.field_36599;
    }

    @Override
    public DensityFunctionTypes.Wrapping.Type type() {
        return DensityFunctionTypes.Wrapping.Type.CACHE2D;
    }
}

