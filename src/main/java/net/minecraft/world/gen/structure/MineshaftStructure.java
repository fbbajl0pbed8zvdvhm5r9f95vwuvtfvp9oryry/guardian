package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.Arrays;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureManager;

public class MineshaftStructure extends StructureFeature<MineshaftConfiguration> {
    public MineshaftStructure(Function<Dynamic<?>, ? extends MineshaftConfiguration> function) {
        super(function);
    }

    @Override
    public boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j) {
        ((WorldGenRandom)random).setLargeFeatureSeed(abstractChunkGenerator.getSeed(), i, j);
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9));
        if (abstractChunkGenerator.m_6816261(biome, Feature.MINESHAFT)) {
            MineshaftConfiguration mineshaftConfiguration = abstractChunkGenerator.m_0567507(biome, Feature.MINESHAFT);
            double d = mineshaftConfiguration.probability;
            return random.nextDouble() < d;
        } else {
            return false;
        }
    }

    @Override
    public StructureFeature.C_5274331 createStructure() {
        return MineshaftStructure.Start::new;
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
        public Start(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_6334195(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            MineshaftConfiguration mineshaftConfiguration = abstractChunkGenerator.m_0567507(biome, Feature.MINESHAFT);
            MineshaftPieces.Room room = new MineshaftPieces.Room(0, this.f_8962140, (i << 4) + 2, (j << 4) + 2, mineshaftConfiguration.variant);
            this.pieces.add(room);
            room.addChildren(room, this.pieces, this.f_8962140);
            this.findBounds();
            if (mineshaftConfiguration.variant == MineshaftStructure.Variant.MESA) {
                int k = -5;
                int l = abstractChunkGenerator.m_6907383() - this.bounds.maxY + this.bounds.getSpanY() / 2 - -5;
                this.bounds.move(0, l, 0);

                for (StructurePiece structurePiece : this.pieces) {
                    structurePiece.move(0, l, 0);
                }
            } else {
                this.moveBelowSeaLevel(abstractChunkGenerator.m_6907383(), this.f_8962140, 10);
            }
        }
    }

    public enum Variant {
        NORMAL("normal"),
        MESA("mesa");

        private static final Map<String, MineshaftStructure.Variant> f_7649997 = Arrays.stream(values())
            .collect(Collectors.toMap(MineshaftStructure.Variant::m_2313201, variant -> (MineshaftStructure.Variant)variant));
        private final String f_6070792;

        Variant(String string) {
            this.f_6070792 = string;
        }

        public String m_2313201() {
            return this.f_6070792;
        }

        public static MineshaftStructure.Variant m_9564096(String string) {
            return f_7649997.get(string);
        }

        public static MineshaftStructure.Variant byIndex(int i) {
            return i >= 0 && i < values().length ? values()[i] : NORMAL;
        }
    }
}

