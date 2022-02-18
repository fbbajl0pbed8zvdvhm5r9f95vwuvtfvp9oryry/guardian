package net.minecraft;

import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.noise.NoiseType;

class class_6568$class_6948 implements class_6916.class_7052, ChunkNoiseSampler.ParentedNoiseType {
    private final NoiseType field_36599;
    private long field_36600 = ChunkPos.MARKER;
    private double field_36601;

    class_6568$class_6948(NoiseType noiseType) {
        this.field_36599 = noiseType;
    }

    @Override
    public double sample(NoiseType.NoisePos pos) {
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
    public NoiseType wrapped() {
        return this.field_36599;
    }

    @Override
    public class_6916.class_6927.class_6928 type() {
        return class_6916.class_6927.class_6928.CACHE2D;
    }
}

