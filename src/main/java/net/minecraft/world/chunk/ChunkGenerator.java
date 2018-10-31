package net.minecraft.world.chunk;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.structure.StructureFeature;

public interface ChunkGenerator<C extends ChunkGeneratorSettings> {
    void m_9109516(ChunkAccess chunkAccess);

    void generate(ChunkAccess chunkAccess);

    void m_6667540(ChunkAccess chunkAccess);

    void carve(WorldGenRegion worldGenRegion, GenerationStep.Carving carving);

    void decorate(WorldGenRegion worldGenRegion);

    default void populate(WorldGenRegion worldGenRegion) {
    }

    List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos);

    @Nullable
    BlockPos findNearestStructure(World world, String string, BlockPos blockPos, int i, boolean bl);

    C getSettings();

    default void tickSpawners(World world, boolean bl, boolean bl2) {
    }

    boolean canGenerateStructure(Biome biome, StructureFeature<? extends Configuration> structureFeature);

    @Nullable
    <C extends Configuration> C getStructureConfiguration(Biome biome, StructureFeature<C> structureFeature);

    BiomeSource getBiomeSource();

    long getSeed();

    int getSpawnHeight();

    int getGenerationDepth();

    default HeightMap m_9027341(int i, int j, HeightMap.Type type) {
        ProtoChunk protoChunk = new ProtoChunk(new ChunkPos(i, j), UpgradeData.EMPTY);
        this.m_9109516(protoChunk);
        this.generate(protoChunk);
        protoChunk.setStatus(ChunkStatus.f_9665686);
        return protoChunk.addHeightMap(type);
    }

    void m_6100832(WorldAccess worldAccess, ChunkAccess chunkAccess, ChunkGenerator<?> chunkGenerator);

    void m_1893809(WorldAccess worldAccess, ChunkAccess chunkAccess, ChunkGenerator<?> chunkGenerator);

    void m_4310609(WorldAccess worldAccess, ChunkAccess chunkAccess, ChunkGenerator<?> chunkGenerator);
}

