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
        if (abstractChunkGenerator.m_00739587(biome, Feature.MINESHAFT)) {
            MineshaftConfiguration mineshaftConfiguration = abstractChunkGenerator.m_00609418(biome, Feature.MINESHAFT);
            double d = mineshaftConfiguration.probability;
            return random.nextDouble() < d;
        } else {
            return false;
        }
    }

    @Override
    public StructureFeature.C_84181435 createStructure() {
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
        public void m_49330310(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            MineshaftConfiguration mineshaftConfiguration = abstractChunkGenerator.m_00609418(biome, Feature.MINESHAFT);
            MineshaftPieces.Room room = new MineshaftPieces.Room(0, this.f_77382534, (i << 4) + 2, (j << 4) + 2, mineshaftConfiguration.variant);
            this.pieces.add(room);
            room.addChildren(room, this.pieces, this.f_77382534);
            this.findBounds();
            if (mineshaftConfiguration.variant == MineshaftStructure.Variant.MESA) {
                int k = -5;
                int l = abstractChunkGenerator.m_11324881() - this.bounds.maxY + this.bounds.getSpanY() / 2 - -5;
                this.bounds.move(0, l, 0);

                for (StructurePiece structurePiece : this.pieces) {
                    structurePiece.move(0, l, 0);
                }
            } else {
                this.moveBelowSeaLevel(abstractChunkGenerator.m_11324881(), this.f_77382534, 10);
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

