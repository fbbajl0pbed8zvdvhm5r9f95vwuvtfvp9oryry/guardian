package net.minecraft;

import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.noise.NoiseType;

class class_6568$class_6951 implements class_6916.class_7052, ChunkNoiseSampler.ParentedNoiseType {
    private final NoiseType field_36612;
    final double[][] field_36613;

    class_6568$class_6951(ChunkNoiseSampler var1, NoiseType noiseType, boolean bl) {
        this.field_36611 = var1;
        this.field_36612 = noiseType;
        this.field_36613 = new double[var1.field_36589 + 1][var1.field_36589 + 1];
        if (bl) {
            for (int i = 0; i <= var1.field_36589; i++) {
                int j = var1.biomeX + i;
                int k = BiomeCoords.toBlock(j);

                for (int l = 0; l <= var1.field_36589; l++) {
                    int m = var1.biomeZ + l;
                    int n = BiomeCoords.toBlock(m);
                    this.field_36613[i][l] = noiseType.sample(new NoiseType.UnblendedNoisePos(k, 0, n));
                }
            }
        }
    }

    @Override
    public double sample(NoiseType.NoisePos pos) {
        int i = BiomeCoords.fromBlock(pos.blockX());
        int j = BiomeCoords.fromBlock(pos.blockZ());
        int k = i - this.field_36611.biomeX;
        int l = j - this.field_36611.biomeZ;
        int m = this.field_36613.length;
        return k >= 0 && l >= 0 && k < m && l < m ? this.field_36613[k][l] : this.field_36612.sample(pos);
    }

    @Override
    public void method_40470(double[] ds, class_6910$class_6911 lvt2) {
        lvt2.method_40478(ds, this);
    }

    @Override
    public NoiseType wrapped() {
        return this.field_36612;
    }

    @Override
    public class_6916.class_6927.class_6928 type() {
        return class_6916.class_6927.class_6928.FLAT_CACHE;
    }
}

