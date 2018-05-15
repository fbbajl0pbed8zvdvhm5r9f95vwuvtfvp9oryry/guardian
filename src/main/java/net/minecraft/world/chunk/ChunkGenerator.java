package net.minecraft.world.chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.StructureStart;

public interface ChunkGenerator<C extends ChunkGeneratorSettings> {
    void generate(ChunkAccess chunkAccess);

    void carve(WorldGenRegion worldGenRegion, GenerationStep.Carving carving);

    void decorate(WorldGenRegion worldGenRegion);

    void populate(WorldGenRegion worldGenRegion);

    List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos);

    @Nullable
    BlockPos findNearestStructure(World world, String string, BlockPos blockPos, boolean bl, int i);

    C getSettings();

    int tickSpawners(World world, boolean bl, boolean bl2);

    boolean canGenerateStructure(Biome biome, StructureFeature<? extends Configuration> structureFeature);

    @Nullable
    Configuration getStructureConfiguration(Biome biome, StructureFeature<? extends Configuration> structureFeature);

    Long2ObjectMap<StructureStart> getStructureStarts(StructureFeature<? extends Configuration> structureFeature);

    Long2ObjectMap<LongSet> getStructureReferences(StructureFeature<? extends Configuration> structureFeature);

    BiomeSource getBiomeSource();

    long getSeed();

    int getSpawnHeight();

    int getGenerationDepth();
}

