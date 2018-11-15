package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.function.Function;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;
import net.minecraft.world.gen.structure.template.StructureManager;

public class IglooStructure extends TempleFeature<FlowerConfiguration> {
    public IglooStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    public String getName() {
        return "Igloo";
    }

    @Override
    public int getLookupRange() {
        return 3;
    }

    @Override
    public StructureStart createStructure(
        WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j
    ) {
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.PLAINS);
        return new IglooStructure.Start(worldAccess, abstractChunkGenerator, worldGenRandom, i, j, biome);
    }

    @Override
    protected int getRandomSalt() {
        return 14357618;
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            FlowerConfiguration flowerConfiguration = abstractChunkGenerator.m_00609418(biome, Feature.IGLOO);
            int k = i * 16;
            int l = j * 16;
            BlockPos blockPos = new BlockPos(k, 90, l);
            BlockRotation blockRotation = BlockRotation.values()[worldGenRandom.nextInt(BlockRotation.values().length)];
            StructureManager structureManager = worldAccess.getStorage().getStructureManager();
            IglooPiece.add(structureManager, blockPos, blockRotation, this.pieces, worldGenRandom, flowerConfiguration);
            this.findBounds(worldAccess);
        }
    }
}

