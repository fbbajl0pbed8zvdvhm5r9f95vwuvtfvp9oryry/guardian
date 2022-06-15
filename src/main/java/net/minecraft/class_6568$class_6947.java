package net.minecraft;

import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.densityfunction.DensityFunction;
import net.minecraft.world.gen.densityfunction.DensityFunctionTypes;

class class_6568$class_6947 implements ChunkNoiseSampler.ParentedNoiseType {
    class_6568$class_6947(ChunkNoiseSampler var1) {
        this.field_36598 = var1;
    }

    @Override
    public DensityFunction wrapped() {
        return DensityFunctionTypes.BlendOffset.INSTANCE;
    }

    @Override
    public DensityFunction apply(DensityFunction.DensityFunctionVisitor visitor) {
        return this.wrapped().apply(visitor);
    }

    @Override
    public double sample(DensityFunction.NoisePos pos) {
        return this.field_36598.method_40535(pos.blockX(), pos.blockZ()).blendingOffset();
    }

    @Override
    public void applyEach(double[] densities, DensityFunction.EachApplier applier) {
        applier.applyEach(densities, this);
    }

    @Override
    public double minValue() {
        return Double.NEGATIVE_INFINITY;
    }

    @Override
    public double maxValue() {
        return Double.POSITIVE_INFINITY;
    }

    @Override
    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return DensityFunctionTypes.BlendOffset.CODEC;
    }
}

