package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;

public class BuriedTreasureStructure extends StructureFeature<BuriedTreasureConfiguration> {
    public BuriedTreasureStructure(Function<Dynamic<?>, ? extends BuriedTreasureConfiguration> function) {
        super(function);
    }

    @Override
    protected boolean isFeatureChunk(ChunkGenerator<?> chunkGenerator, Random random, int i, int j) {
        Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), null);
        if (chunkGenerator.canGenerateStructure(biome, Feature.BURIED_TREASURE)) {
            ((WorldGenRandom)random).setLargeFeatureWithSalt(chunkGenerator.getSeed(), i, j, 10387320);
            BuriedTreasureConfiguration buriedTreasureConfiguration = chunkGenerator.getStructureConfiguration(biome, Feature.BURIED_TREASURE);
            return random.nextFloat() < buriedTreasureConfiguration.probability;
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
        Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), null);
        return new BuriedTreasureStructure.Start(worldAccess, chunkGenerator, worldGenRandom, i, j, biome);
    }

    @Override
    protected String getName() {
        return "Buried_Treasure";
    }

    @Override
    public int getLookupRange() {
        return 1;
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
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

