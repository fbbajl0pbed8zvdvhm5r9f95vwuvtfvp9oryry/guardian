package net.minecraft;

import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.densityfunction.DensityFunction;
import net.minecraft.world.gen.densityfunction.DensityFunctionTypes;

class class_6568$class_6951 implements DensityFunctionTypes.Wrapper, ChunkNoiseSampler.ParentedNoiseType {
    private final DensityFunction field_36612;
    final double[][] field_36613;

    class_6568$class_6951(ChunkNoiseSampler var1, DensityFunction densityFunction, boolean bl) {
        this.field_36611 = var1;
        this.field_36612 = densityFunction;
        this.field_36613 = new double[var1.field_36589 + 1][var1.field_36589 + 1];
        if (bl) {
            for (int i = 0; i <= var1.field_36589; i++) {
                int j = var1.biomeX + i;
                int k = BiomeCoords.toBlock(j);

                for (int l = 0; l <= var1.field_36589; l++) {
                    int m = var1.biomeZ + l;
                    int n = BiomeCoords.toBlock(m);
                    this.field_36613[i][l] = densityFunction.sample(new DensityFunction.UnblendedNoisePos(k, 0, n));
                }
            }
        }
    }

    @Override
    public double sample(DensityFunction.NoisePos pos) {
        int i = BiomeCoords.fromBlock(pos.blockX());
        int j = BiomeCoords.fromBlock(pos.blockZ());
        int k = i - this.field_36611.biomeX;
        int l = j - this.field_36611.biomeZ;
        int m = this.field_36613.length;
        return k >= 0 && l >= 0 && k < m && l < m ? this.field_36613[k][l] : this.field_36612.sample(pos);
    }

    @Override
    public void applyEach(double[] densities, DensityFunction.EachApplier applier) {
        applier.applyEach(densities, this);
    }

    @Override
    public DensityFunction wrapped() {
        return this.field_36612;
    }

    @Override
    public DensityFunctionTypes.Wrapping.Type type() {
        return DensityFunctionTypes.Wrapping.Type.FLAT_CACHE;
    }
}

