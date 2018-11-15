package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;

public class BuriedTreasureStructure extends StructureFeature<BuriedTreasureConfiguration> {
    public BuriedTreasureStructure(Function<Dynamic<?>, ? extends BuriedTreasureConfiguration> function) {
        super(function);
    }

    @Override
    public boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j) {
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), null);
        if (abstractChunkGenerator.m_00739587(biome, Feature.BURIED_TREASURE)) {
            ((WorldGenRandom)random).setLargeFeatureWithSalt(abstractChunkGenerator.getSeed(), i, j, 10387320);
            BuriedTreasureConfiguration buriedTreasureConfiguration = abstractChunkGenerator.m_00609418(biome, Feature.BURIED_TREASURE);
            return random.nextFloat() < buriedTreasureConfiguration.probability;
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
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), null);
        return new BuriedTreasureStructure.Start(worldAccess, worldGenRandom, i, j, biome);
    }

    @Override
    public String getName() {
        return "Buried_Treasure";
    }

    @Override
    public int getLookupRange() {
        return 1;
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(WorldAccess worldAccess, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            int k = i * 16;
            int l = j * 16;
            BlockPos blockPos = new BlockPos(k + 9, 90, l + 9);
            this.pieces.add(new BuriedTreasurePieces.BuriedTreasure(blockPos));
            this.findBounds(worldAccess);
        }

        @Override
        public BlockPos getLocatePos() {
            return new BlockPos((this.chunkX << 4) + 9, 0, (this.chunkZ << 4) + 9);
        }
    }
}

