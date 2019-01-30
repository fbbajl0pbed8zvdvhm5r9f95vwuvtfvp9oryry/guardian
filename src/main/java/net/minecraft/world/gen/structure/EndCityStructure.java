package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;
import net.minecraft.world.gen.structure.template.StructureManager;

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
            Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9));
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
    public StructureFeature.C_84181435 createStructure() {
        return EndCityStructure.Start::new;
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

        int m = (i << 4) + 7;
        int n = (j << 4) + 7;
        int o = abstractChunkGenerator.m_75724241(m, n, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        int p = abstractChunkGenerator.m_75724241(m, n + l, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        int q = abstractChunkGenerator.m_75724241(m + k, n, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        int r = abstractChunkGenerator.m_75724241(m + k, n + l, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        return Math.min(Math.min(o, p), Math.min(q, r));
    }

    public static class Start extends StructureStart {
        public Start(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_49330310(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            BlockRotation blockRotation = BlockRotation.values()[this.f_77382534.nextInt(BlockRotation.values().length)];
            int k = EndCityStructure.getY(i, j, abstractChunkGenerator);
            if (k >= 60) {
                BlockPos blockPos = new BlockPos(i * 16 + 8, k, j * 16 + 8);
                EndCityPieces.startHouseTower(structureManager, blockPos, blockRotation, this.pieces, this.f_77382534);
                this.findBounds();
            }
        }
    }
}

