package net.minecraft;

import com.mojang.serialization.Codec;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.noise.NoiseType;

class class_6568$class_6947 implements ChunkNoiseSampler.ParentedNoiseType {
    class_6568$class_6947(ChunkNoiseSampler var1) {
        this.field_36598 = var1;
    }

    @Override
    public NoiseType wrapped() {
        return class_6916.class_6921.INSTANCE;
    }

    @Override
    public double sample(NoiseType.NoisePos pos) {
        return this.field_36598.method_40535(pos.blockX(), pos.blockZ()).blendingOffset();
    }

    @Override
    public void method_40470(double[] ds, class_6910$class_6911 lvt2) {
        lvt2.method_40478(ds, this);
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
    public Codec<? extends NoiseType> method_41062() {
        return class_6916.class_6921.field_37081;
    }
}

