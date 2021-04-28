package net.minecraft;

import java.util.function.Consumer;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.NoiseInterpolator;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;

class class_3754$class_6356 implements class_6357 {
    private final NoiseInterpolator field_33646;
    private final NoiseInterpolator field_33647;
    private final NoiseInterpolator field_33648;
    private final NoiseInterpolator field_33649;
    private double field_33650;

    public class_3754$class_6356(NoiseChunkGenerator var1, ChunkPos chunkPos, int i) {
        this.field_33645 = var1;
        this.field_33646 = new NoiseInterpolator(
            NoiseChunkGenerator.method_36389(var1),
            NoiseChunkGenerator.method_36390(var1),
            NoiseChunkGenerator.method_36391(var1),
            chunkPos,
            i,
            NoiseChunkGenerator.method_36465(var1)::method_36471
        );
        this.field_33647 = new NoiseInterpolator(
            NoiseChunkGenerator.method_36389(var1),
            NoiseChunkGenerator.method_36390(var1),
            NoiseChunkGenerator.method_36391(var1),
            chunkPos,
            i,
            NoiseChunkGenerator.method_36465(var1)::method_36474
        );
        this.field_33648 = new NoiseInterpolator(
            NoiseChunkGenerator.method_36389(var1),
            NoiseChunkGenerator.method_36390(var1),
            NoiseChunkGenerator.method_36391(var1),
            chunkPos,
            i,
            NoiseChunkGenerator.method_36465(var1)::method_36475
        );
        this.field_33649 = new NoiseInterpolator(
            NoiseChunkGenerator.method_36389(var1),
            NoiseChunkGenerator.method_36390(var1),
            NoiseChunkGenerator.method_36391(var1),
            chunkPos,
            i,
            NoiseChunkGenerator.method_36465(var1)::method_36476
        );
    }

    public class_6357 method_36466(double d) {
        this.field_33650 = d;
        return this;
    }

    @Override
    public double sample(double d, int i, int j, int k) {
        double e = this.field_33646.sampleNoise(this.field_33650);
        double f = this.field_33647.sampleNoise(this.field_33650);
        double g = this.field_33648.sampleNoise(this.field_33650);
        double h = this.field_33649.sampleNoise(this.field_33650);
        return NoiseChunkGenerator.method_36465(this.field_33645).method_36470(d, i, j, k, e, f, g, h, this.field_33645.getMinimumY());
    }

    public void method_36467(Consumer<NoiseInterpolator> consumer) {
        consumer.accept(this.field_33646);
        consumer.accept(this.field_33647);
        consumer.accept(this.field_33648);
        consumer.accept(this.field_33649);
    }
}

