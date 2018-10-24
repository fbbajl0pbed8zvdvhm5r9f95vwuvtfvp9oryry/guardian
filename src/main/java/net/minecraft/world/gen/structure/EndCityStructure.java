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
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class EndCityStructure extends StructureFeature<FlowerConfiguration> {
    public EndCityStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected ChunkPos getPotentialFeatureChunkPos(ChunkGenerator<?> chunkGenerator, Random random, int i, int j, int k, int l) {
        int m = chunkGenerator.getSettings().getEndCitySpacing();
        int n = chunkGenerator.getSettings().getEndCitySeparation();
        int o = i + m * k;
        int p = j + m * l;
        int q = o < 0 ? o - m + 1 : o;
        int r = p < 0 ? p - m + 1 : p;
        int s = q / m;
        int t = r / m;
        ((WorldGenRandom)random).setLargeFeatureWithSalt(chunkGenerator.getSeed(), s, t, 10387313);
        s *= m;
        t *= m;
        s += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        t += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        return new ChunkPos(s, t);
    }

    @Override
    protected boolean isFeatureChunk(ChunkGenerator<?> chunkGenerator, Random random, int i, int j) {
        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(chunkGenerator, random, i, j, 0, 0);
        if (i == chunkPos.x && j == chunkPos.z) {
            Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
            if (!chunkGenerator.canGenerateStructure(biome, Feature.END_CITY)) {
                return false;
            }

            int k = getY(i, j, chunkGenerator);
            return k >= 60;
        } else {
            return false;
        }
    }

    @Override
    protected boolean canGenerateStructures(WorldAccess worldAccess) {
        return worldAccess.getData().allowStructures();
    }

    @Override
    protected StructureStart createStructure(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j) {
        Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
        return new EndCityStructure.Start(worldAccess, chunkGenerator, worldGenRandom, i, j, biome);
    }

    @Override
    protected String getName() {
        return "EndCity";
    }

    @Override
    public int getLookupRange() {
        return 8;
    }

    private static int getY(int i, int j, ChunkGenerator<?> chunkGenerator) {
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

        HeightMap heightMap = chunkGenerator.m_07821243(i, j, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        int m = heightMap.m_36446424(7, 7);
        int n = heightMap.m_36446424(7, 7 + l);
        int o = heightMap.m_36446424(7 + k, 7);
        int p = heightMap.m_36446424(7 + k, 7 + l);
        return Math.min(Math.min(m, n), Math.min(o, p));
    }

    public static class Start extends StructureStart {
        private boolean valid;

        public Start() {
        }

        public Start(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            BlockRotation blockRotation = BlockRotation.values()[worldGenRandom.nextInt(BlockRotation.values().length)];
            int k = EndCityStructure.getY(i, j, chunkGenerator);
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

