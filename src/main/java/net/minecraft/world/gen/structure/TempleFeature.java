package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.WorldGenRandom;

public abstract class TempleFeature<C extends Configuration> extends StructureFeature<C> {
    public TempleFeature(Function<Dynamic<?>, ? extends C> function) {
        super(function);
    }

    @Override
    protected ChunkPos getPotentialFeatureChunkPos(ChunkGenerator<?> chunkGenerator, Random random, int i, int j, int k, int l) {
        int m = this.getSpacing(chunkGenerator);
        int n = this.getSeparation(chunkGenerator);
        int o = i + m * k;
        int p = j + m * l;
        int q = o < 0 ? o - m + 1 : o;
        int r = p < 0 ? p - m + 1 : p;
        int s = q / m;
        int t = r / m;
        ((WorldGenRandom)random).setLargeFeatureWithSalt(chunkGenerator.getSeed(), s, t, this.getRandomSalt());
        s *= m;
        t *= m;
        s += random.nextInt(m - n);
        t += random.nextInt(m - n);
        return new ChunkPos(s, t);
    }

    @Override
    protected boolean isFeatureChunk(ChunkGenerator<?> chunkGenerator, Random random, int i, int j) {
        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(chunkGenerator, random, i, j, 0, 0);
        if (i == chunkPos.x && j == chunkPos.z) {
            Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos(i * 16 + 9, 0, j * 16 + 9), null);
            if (chunkGenerator.canGenerateStructure(biome, this)) {
                return true;
            }
        }

        return false;
    }

    protected int getSpacing(ChunkGenerator<?> chunkGenerator) {
        return chunkGenerator.getSettings().getTemplesSpacing();
    }

    protected int getSeparation(ChunkGenerator<?> chunkGenerator) {
        return chunkGenerator.getSettings().getTemplesSeparation();
    }

    @Override
    protected boolean canGenerateStructures(WorldAccess worldAccess) {
        return worldAccess.getData().allowStructures();
    }

    @Override
    protected abstract StructureStart createStructure(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j);

    protected abstract int getRandomSalt();
}

