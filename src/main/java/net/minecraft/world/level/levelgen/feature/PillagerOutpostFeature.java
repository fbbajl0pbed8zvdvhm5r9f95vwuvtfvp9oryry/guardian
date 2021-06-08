package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.configurations.JigsawConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;

public class PillagerOutpostFeature extends JigsawFeature {
    /**
     * List of enemies that can spawn in the Pillage Outpost.
     */
    private static final WeightedRandomList<MobSpawnSettings.SpawnerData> OUTPOST_ENEMIES = WeightedRandomList.create(
        new MobSpawnSettings.SpawnerData(EntityType.PILLAGER, 1, 1, 1)
    );

    public PillagerOutpostFeature(Codec<JigsawConfiguration> codec) {
        super(codec, 0, true, true);
    }

    @Override
    public WeightedRandomList<MobSpawnSettings.SpawnerData> getSpecialEnemies() {
        return OUTPOST_ENEMIES;
    }

    protected boolean isFeatureChunk(
        ChunkGenerator chunkGenerator,
        BiomeSource biomeSource,
        long l,
        WorldgenRandom worldgenRandom,
        ChunkPos chunkPos,
        Biome biome,
        ChunkPos chunkPos2,
        JigsawConfiguration jigsawConfiguration,
        LevelHeightAccessor levelHeightAccessor
    ) {
        int i = chunkPos.x >> 4;
        int j = chunkPos.z >> 4;
        worldgenRandom.setSeed(i ^ j << 4 ^ l);
        worldgenRandom.nextInt();
        return worldgenRandom.nextInt(5) != 0 ? false : !this.isNearVillage(chunkGenerator, l, worldgenRandom, chunkPos);
    }

    private boolean isNearVillage(ChunkGenerator chunkGenerator, long seed, WorldgenRandom random, ChunkPos chunkPos) {
        StructureFeatureConfiguration structureFeatureConfiguration = chunkGenerator.getSettings().getConfig(StructureFeature.VILLAGE);
        if (structureFeatureConfiguration == null) {
            return false;
        }

        int i = chunkPos.x;
        int j = chunkPos.z;

        for (int k = i - 10; k <= i + 10; k++) {
            for (int l = j - 10; l <= j + 10; l++) {
                ChunkPos chunkPos2 = StructureFeature.VILLAGE.getPotentialFeatureChunk(structureFeatureConfiguration, seed, random, k, l);
                if (k == chunkPos2.x && l == chunkPos2.z) {
                    return true;
                }
            }
        }

        return false;
    }
}

