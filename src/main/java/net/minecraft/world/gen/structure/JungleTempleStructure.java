package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class JungleTempleStructure extends TempleFeature<FlowerConfiguration> {
    public JungleTempleStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    public String getName() {
        return "Jungle_Pyramid";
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
        return new JungleTempleStructure.Start(worldAccess, worldGenRandom, i, j, biome);
    }

    @Override
    protected int getRandomSalt() {
        return 14357619;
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

