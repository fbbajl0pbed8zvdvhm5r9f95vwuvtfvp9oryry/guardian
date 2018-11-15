package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.WorldGenRandom;

public abstract class TempleFeature<C extends Configuration> extends StructureFeature<C> {
    public TempleFeature(Function<Dynamic<?>, ? extends C> function) {
        super(function);
    }

    @Override
    protected ChunkPos getPotentialFeatureChunkPos(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j, int k, int l) {
        int m = this.getSpacing(abstractChunkGenerator);
        int n = this.getSeparation(abstractChunkGenerator);
        int o = i + m * k;
        int p = j + m * l;
        int q = o < 0 ? o - m + 1 : o;
        int r = p < 0 ? p - m + 1 : p;
        int s = q / m;
        int t = r / m;
        ((WorldGenRandom)random).setLargeFeatureWithSalt(abstractChunkGenerator.getSeed(), s, t, this.getRandomSalt());
        s *= m;
        t *= m;
        s += random.nextInt(m - n);
        t += random.nextInt(m - n);
        return new ChunkPos(s, t);
    }

    @Override
    public boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j) {
        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(abstractChunkGenerator, random, i, j, 0, 0);
        if (i == chunkPos.x && j == chunkPos.z) {
            Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos(i * 16 + 9, 0, j * 16 + 9), null);
            if (abstractChunkGenerator.m_00739587(biome, this)) {
                return true;
            }
        }

        return false;
    }

    protected int getSpacing(AbstractChunkGenerator<?> abstractChunkGenerator) {
        return abstractChunkGenerator.m_85794930().m_01065136();
    }

    protected int getSeparation(AbstractChunkGenerator<?> abstractChunkGenerator) {
        return abstractChunkGenerator.m_85794930().m_95480485();
    }

    @Override
    public boolean canGenerateStructures(WorldAccess worldAccess) {
        return worldAccess.getData().allowStructures();
    }

    protected abstract int getRandomSalt();
}

