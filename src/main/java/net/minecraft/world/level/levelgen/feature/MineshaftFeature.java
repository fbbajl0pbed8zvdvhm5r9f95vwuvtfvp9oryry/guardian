package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.MineShaftPieces;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

public class MineshaftFeature extends StructureFeature<MineshaftConfiguration> {
    public MineshaftFeature(Function<Dynamic<?>, ? extends MineshaftConfiguration> function) {
        super(function);
    }

    public boolean isFeatureChunk(ChunkGenerator<?> chunkGenerator, Random random, int i, int j) {
        ((WorldgenRandom)random).setLargeFeatureSeed(chunkGenerator.getSeed(), i, j);
        Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9));
        if (chunkGenerator.isBiomeValidStartForStructure(biome, Feature.MINESHAFT)) {
            MineshaftConfiguration mineshaftConfiguration = (MineshaftConfiguration)chunkGenerator.getStructureConfiguration(biome, Feature.MINESHAFT);
            double d = mineshaftConfiguration.probability;
            return random.nextDouble() < d;
        } else {
            return false;
        }
    }

    public StructureFeature.StructureStartFactory getStartFactory() {
        return MineShaftStart::new;
    }

    public String getFeatureName() {
        return "Mineshaft";
    }

    public int getLookupRange() {
        return 8;
    }

    public static class MineShaftStart extends StructureStart {
        public MineShaftStart(StructureFeature<?> structureFeature, int i, int j, Biome biome, BoundingBox boundingBox, int k, long l) {
            super(structureFeature, i, j, biome, boundingBox, k, l);
        }

        public void generatePieces(ChunkGenerator<?> chunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            MineshaftConfiguration mineshaftConfiguration = (MineshaftConfiguration)chunkGenerator.getStructureConfiguration(biome, Feature.MINESHAFT);
            MineShaftPieces.MineShaftRoom mineShaftRoom = new MineShaftPieces.MineShaftRoom(0, this.random, (i << 4) + 2, (j << 4) + 2, mineshaftConfiguration.type);
            this.pieces.add(mineShaftRoom);
            mineShaftRoom.addChildren(mineShaftRoom, this.pieces, this.random);
            this.calculateBoundingBox();
            if (mineshaftConfiguration.type == MineshaftFeature.Type.MESA) {
                int k = true;
                int l = chunkGenerator.getSeaLevel() - this.boundingBox.y1 + this.boundingBox.getYSpan() / 2 - -5;
                this.boundingBox.move(0, l, 0);
                Iterator var10 = this.pieces.iterator();

                while(var10.hasNext()) {
                    StructurePiece structurePiece = (StructurePiece)var10.next();
                    structurePiece.move(0, l, 0);
                }
            } else {
                this.moveBelowSeaLevel(chunkGenerator.getSeaLevel(), this.random, 10);
            }

        }
    }

    public static enum Type {
        NORMAL("normal"),
        MESA("mesa");

        private static final Map<String, Type> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(Type::getName, (type) -> {
            return type;
        }));
        private final String name;

        private Type(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }

        public static Type byName(String string) {
            return (Type)BY_NAME.get(string);
        }

        public static Type byId(int i) {
            return i >= 0 && i < values().length ? values()[i] : NORMAL;
        }
    }
}

