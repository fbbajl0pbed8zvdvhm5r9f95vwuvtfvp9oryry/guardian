package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.WorldGenRandom;

public abstract class TempleFeature<C extends Configuration> extends StructureFeature {
    private final int f_83180354 = 8;

    @Override
    protected boolean isFeatureChunk(ChunkGenerator chunkGenerator, Random random, int i, int j) {
        int k = this.getSpacing(chunkGenerator);
        int l = i < 0 ? i - k - 1 : i;
        int m = j < 0 ? j - k - 1 : j;
        int n = l / k;
        int o = m / k;
        ((WorldGenRandom)random).setLargeFeatureWithSalt(chunkGenerator.getSeed(), n, o, this.getRandomSalt());
        n *= k;
        o *= k;
        n += random.nextInt(k - 8);
        o += random.nextInt(k - 8);
        if (i == n && j == o) {
            Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos(i * 16 + 9, 0, j * 16 + 9), null);
            if (chunkGenerator.canGenerateStructure(biome, this)) {
                return true;
            }
        }

        return false;
    }

    protected int getSpacing(ChunkGenerator chunkGenerator) {
        return chunkGenerator.getSettings().getTemplesSpacing();
    }

    @Override
    protected boolean canGenerateStructures(WorldAccess worldAccess) {
        return worldAccess.getData().allowStructures();
    }

    @Override
    protected abstract StructureStart createStructure(WorldAccess worldAccess, ChunkGenerator chunkGenerator, WorldGenRandom worldGenRandom, int i, int j);

    protected abstract int getRandomSalt();
}

