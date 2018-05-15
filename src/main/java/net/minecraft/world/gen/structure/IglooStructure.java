package net.minecraft.world.gen.structure;

import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureManager;

public class IglooStructure extends TempleFeature<IglooConfiguration> {
    @Override
    protected String getName() {
        return "Igloo";
    }

    @Override
    protected int getLookupRange() {
        return 3;
    }

    @Override
    protected StructureStart createStructure(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j) {
        Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.PLAINS);
        return new IglooStructure.Start(worldAccess, chunkGenerator, worldGenRandom, i, j, biome);
    }

    @Override
    protected int getRandomSalt() {
        return 14357618;
    }

    @Override
    protected String m_31384312() {
        return "Temple";
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            IglooConfiguration iglooConfiguration = (IglooConfiguration)chunkGenerator.getStructureConfiguration(biome, Feature.IGLOO);
            int k = i * 16;
            int l = j * 16;
            BlockPos blockPos = new BlockPos(k, 90, l);
            BlockRotation blockRotation = BlockRotation.values()[worldGenRandom.nextInt(BlockRotation.values().length)];
            StructureManager structureManager = worldAccess.getStorage().getStructureManager();
            IglooPiece.add(structureManager, blockPos, blockRotation, this.pieces, worldGenRandom, iglooConfiguration);
            this.findBounds(worldAccess);
        }
    }
}

