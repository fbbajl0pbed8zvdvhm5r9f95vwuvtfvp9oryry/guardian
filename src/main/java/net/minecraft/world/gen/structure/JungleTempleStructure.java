package net.minecraft.world.gen.structure;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;

public class JungleTempleStructure extends TempleFeature<JungleTempleConfiguration> {
    @Override
    protected String getName() {
        return "Jungle_Pyramid";
    }

    @Override
    protected int getLookupRange() {
        return 3;
    }

    @Override
    protected StructureStart createStructure(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j) {
        Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.PLAINS);
        return new JungleTempleStructure.Start(worldAccess, worldGenRandom, i, j, biome);
    }

    @Override
    protected int getRandomSalt() {
        return 14357619;
    }

    @Override
    protected String m_31384312() {
        return "Temple";
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(WorldAccess worldAccess, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            JungleTemplePiece jungleTemplePiece = new JungleTemplePiece(worldGenRandom, i * 16, j * 16);
            this.pieces.add(jungleTemplePiece);
            this.findBounds(worldAccess);
        }
    }
}

