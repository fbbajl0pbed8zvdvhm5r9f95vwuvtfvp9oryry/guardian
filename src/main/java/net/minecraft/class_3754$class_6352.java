package net.minecraft;

import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.BlockSource;
import net.minecraft.world.gen.ChunkRandom;
import net.minecraft.world.gen.NoiseInterpolator;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;

class class_3754$class_6352 implements BlockSource {
    private final NoiseInterpolator field_33581;
    private final NoiseInterpolator field_33582;
    private final NoiseInterpolator field_33583;
    private double field_33584;
    private final long field_33585;
    private final ChunkRandom field_33586;

    public class_3754$class_6352(NoiseChunkGenerator var1, ChunkPos chunkPos, int i, long l) {
        this.field_33580 = var1;
        this.field_33586 = new ChunkRandom();
        this.field_33581 = new NoiseInterpolator(
            NoiseChunkGenerator.method_36389(var1),
            NoiseChunkGenerator.method_36390(var1),
            NoiseChunkGenerator.method_36391(var1),
            chunkPos,
            i,
            NoiseChunkGenerator.method_36392(var1)::method_36401
        );
        this.field_33582 = new NoiseInterpolator(
            NoiseChunkGenerator.method_36389(var1),
            NoiseChunkGenerator.method_36390(var1),
            NoiseChunkGenerator.method_36391(var1),
            chunkPos,
            i,
            NoiseChunkGenerator.method_36392(var1)::method_36404
        );
        this.field_33583 = new NoiseInterpolator(
            NoiseChunkGenerator.method_36389(var1),
            NoiseChunkGenerator.method_36390(var1),
            NoiseChunkGenerator.method_36391(var1),
            chunkPos,
            i,
            NoiseChunkGenerator.method_36392(var1)::method_36405
        );
        this.field_33585 = l;
    }

    public void method_36395(Consumer<NoiseInterpolator> consumer) {
        consumer.accept(this.field_33581);
        consumer.accept(this.field_33582);
        consumer.accept(this.field_33583);
    }

    public void method_36394(double d) {
        this.field_33584 = d;
    }

    @Override
    public BlockState sample(int x, int y, int z) {
        double d = this.field_33581.sampleNoise(this.field_33584);
        double e = this.field_33582.sampleNoise(this.field_33584);
        double f = this.field_33583.sampleNoise(this.field_33584);
        this.field_33586.setGrimstoneSeed(this.field_33585, x, y, z);
        return NoiseChunkGenerator.method_36392(this.field_33580).method_36400(this.field_33586, y, d, e, f);
    }
}

