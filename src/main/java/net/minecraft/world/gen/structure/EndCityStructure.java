package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class EndCityStructure extends StructureFeature<FlowerConfiguration> {
    public EndCityStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected ChunkPos getPotentialFeatureChunkPos(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j, int k, int l) {
        int m = abstractChunkGenerator.m_85794930().m_30003513();
        int n = abstractChunkGenerator.m_85794930().m_53348298();
        int o = i + m * k;
        int p = j + m * l;
        int q = o < 0 ? o - m + 1 : o;
        int r = p < 0 ? p - m + 1 : p;
        int s = q / m;
        int t = r / m;
        ((WorldGenRandom)random).setLargeFeatureWithSalt(abstractChunkGenerator.getSeed(), s, t, 10387313);
        s *= m;
        t *= m;
        s += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        t += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        return new ChunkPos(s, t);
    }

    @Override
    public boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j) {
        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(abstractChunkGenerator, random, i, j, 0, 0);
        if (i == chunkPos.x && j == chunkPos.z) {
            Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
            if (!abstractChunkGenerator.m_00739587(biome, Feature.END_CITY)) {
                return false;
            }

            int k = getY(i, j, abstractChunkGenerator);
            return k >= 60;
        } else {
            return false;
        }
    }

    @Override
    public boolean canGenerateStructures(WorldAccess worldAccess) {
        return worldAccess.getData().allowStructures();
    }

    @Override
    public StructureStart createStructure(
        WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j
    ) {
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
        return new EndCityStructure.Start(worldAccess, abstractChunkGenerator, worldGenRandom, i, j, biome);
    }

    @Override
    public String getName() {
        return "EndCity";
    }

    @Override
    public int getLookupRange() {
        return 8;
    }

    private static int getY(int i, int j, AbstractChunkGenerator<?> abstractChunkGenerator) {
        Random random = new Random(i + j * 10387313);
        BlockRotation blockRotation = BlockRotation.values()[random.nextInt(BlockRotation.values().length)];
        int k = 5;
        int l = 5;
        if (blockRotation == BlockRotation.CLOCKWISE_90) {
            k = -5;
        } else if (blockRotation == BlockRotation.CLOCKWISE_180) {
            k = -5;
            l = -5;
        } else if (blockRotation == BlockRotation.COUNTERCLOCKWISE_90) {
            l = -5;
        }

        int m = abstractChunkGenerator.m_07203520(i + 7, j + 7, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        int n = abstractChunkGenerator.m_07203520(i + 7, j + 7 + l, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        int o = abstractChunkGenerator.m_07203520(i + 7 + k, j + 7, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        int p = abstractChunkGenerator.m_07203520(i + 7 + k, j + 7 + l, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        return Math.min(Math.min(m, n), Math.min(o, p));
    }

    public static class Start extends StructureStart {
        private boolean valid;

        public Start() {
        }

        public Start(WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            BlockRotation blockRotation = BlockRotation.values()[worldGenRandom.nextInt(BlockRotation.values().length)];
            int k = EndCityStructure.getY(i, j, abstractChunkGenerator);
            if (k < 60) {
                this.valid = false;
            } else {
                BlockPos blockPos = new BlockPos(i * 16 + 8, k, j * 16 + 8);
                EndCityPieces.startHouseTower(worldAccess.getStorage().getStructureManager(), blockPos, blockRotation, this.pieces, worldGenRandom);
                this.findBounds(worldAccess);
                this.valid = true;
            }
        }

        @Override
        public boolean isValid() {
            return this.valid;
        }
    }
}

