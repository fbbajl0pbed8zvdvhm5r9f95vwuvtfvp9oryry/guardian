package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.configurations.MultiJigsawConfiguration;
import net.minecraft.world.level.levelgen.structure.BeardedStructureStart;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

public class BastionFeature extends StructureFeature<MultiJigsawConfiguration> {
    public BastionFeature(Function<Dynamic<?>, ? extends MultiJigsawConfiguration> function) {
        super(function);
    }

    protected int getSpacing(DimensionType dimensionType, ChunkGeneratorSettings chunkGeneratorSettings) {
        return chunkGeneratorSettings.getRareNetherStructureSpacing();
    }

    protected int getSeparation(DimensionType dimensionType, ChunkGeneratorSettings chunkGeneratorSettings) {
        return chunkGeneratorSettings.getRareNetherStructureSeparation();
    }

    protected int getRandomSalt(ChunkGeneratorSettings chunkGeneratorSettings) {
        return chunkGeneratorSettings.getRareNetherStructureSalt();
    }

    protected boolean isFeatureChunk(BiomeManager biomeManager, ChunkGenerator<?> chunkGenerator, WorldgenRandom worldgenRandom, int i, int j, Biome biome, ChunkPos chunkPos) {
        return worldgenRandom.nextInt(6) >= 2;
    }

    public StructureFeature.StructureStartFactory getStartFactory() {
        return FeatureStart::new;
    }

    public String getFeatureName() {
        return "Bastion_Remnant";
    }

    public int getLookupRange() {
        return 8;
    }

    public static class FeatureStart extends BeardedStructureStart {
        public FeatureStart(StructureFeature<?> structureFeature, int i, int j, BoundingBox boundingBox, int k, long l) {
            super(structureFeature, i, j, boundingBox, k, l);
        }

        public void generatePieces(ChunkGenerator<?> chunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            MultiJigsawConfiguration multiJigsawConfiguration = (MultiJigsawConfiguration)chunkGenerator.getStructureConfiguration(biome, Feature.BASTION_REMNANT);
            BlockPos blockPos = new BlockPos(i * 16, 33, j * 16);
            BastionPieces.addPieces(chunkGenerator, structureManager, blockPos, this.pieces, this.random, multiJigsawConfiguration);
            this.calculateBoundingBox();
        }
    }
}

