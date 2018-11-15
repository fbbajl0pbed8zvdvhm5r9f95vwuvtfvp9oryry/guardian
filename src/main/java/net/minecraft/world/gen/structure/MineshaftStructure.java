package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.Arrays;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;

public class MineshaftStructure extends StructureFeature<MineshaftConfiguration> {
    public MineshaftStructure(Function<Dynamic<?>, ? extends MineshaftConfiguration> function) {
        super(function);
    }

    @Override
    public boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j) {
        ((WorldGenRandom)random).setLargeFeatureSeed(abstractChunkGenerator.getSeed(), i, j);
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
        if (abstractChunkGenerator.m_00739587(biome, Feature.MINESHAFT)) {
            MineshaftConfiguration mineshaftConfiguration = abstractChunkGenerator.m_00609418(biome, Feature.MINESHAFT);
            double d = mineshaftConfiguration.probability;
            return random.nextDouble() < d;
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
        return new MineshaftStructure.Start(worldAccess, abstractChunkGenerator, worldGenRandom, i, j, biome);
    }

    @Override
    public String getName() {
        return "Mineshaft";
    }

    @Override
    public int getLookupRange() {
        return 8;
    }

    public static class Start extends StructureStart {
        private MineshaftStructure.Variant variant;

        public Start() {
        }

        public Start(WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            MineshaftConfiguration mineshaftConfiguration = abstractChunkGenerator.m_00609418(biome, Feature.MINESHAFT);
            this.variant = mineshaftConfiguration.variant;
            MineshaftPieces.Room room = new MineshaftPieces.Room(0, worldGenRandom, (i << 4) + 2, (j << 4) + 2, this.variant);
            this.pieces.add(room);
            room.addChildren(room, this.pieces, worldGenRandom);
            this.findBounds(worldAccess);
            if (mineshaftConfiguration.variant == MineshaftStructure.Variant.MESA) {
                int k = -5;
                int l = worldAccess.getSeaLevel() - this.bounds.maxY + this.bounds.getSpanY() / 2 - -5;
                this.bounds.move(0, l, 0);

                for (StructurePiece structurePiece : this.pieces) {
                    structurePiece.move(0, l, 0);
                }
            } else {
                this.moveBelowSeaLevel(worldAccess, worldGenRandom, 10);
            }
        }
    }

    public enum Variant {
        NORMAL("normal"),
        MESA("mesa");

        private static final Map<String, MineshaftStructure.Variant> f_83106931 = Arrays.stream(values())
            .collect(Collectors.toMap(MineshaftStructure.Variant::m_40191637, variant -> (MineshaftStructure.Variant)variant));
        private final String f_91040249;

        Variant(String string) {
            this.f_91040249 = string;
        }

        public String m_40191637() {
            return this.f_91040249;
        }

        public static MineshaftStructure.Variant m_53401761(String string) {
            return f_83106931.get(string);
        }

        public static MineshaftStructure.Variant byIndex(int i) {
            return i >= 0 && i < values().length ? values()[i] : NORMAL;
        }
    }
}

