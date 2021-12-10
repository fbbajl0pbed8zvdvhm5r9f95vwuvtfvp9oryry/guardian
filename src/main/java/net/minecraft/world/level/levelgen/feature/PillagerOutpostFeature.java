package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.configurations.JigsawConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGeneratorSupplier;

public class PillagerOutpostFeature extends JigsawFeature {
    /**
     * List of enemies that can spawn in the Pillage Outpost.
     */
    public static final WeightedRandomList<MobSpawnSettings.SpawnerData> OUTPOST_ENEMIES = WeightedRandomList.create(
        new MobSpawnSettings.SpawnerData(EntityType.PILLAGER, 1, 1, 1)
    );

    public PillagerOutpostFeature(Codec<JigsawConfiguration> codec) {
        super(codec, 0, true, true, PillagerOutpostFeature::checkLocation);
    }

    private static boolean checkLocation(PieceGeneratorSupplier.Context<JigsawConfiguration> context) {
        int i = context.chunkPos().x >> 4;
        int j = context.chunkPos().z >> 4;
        WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
        worldgenRandom.setSeed(i ^ j << 4 ^ context.seed());
        worldgenRandom.nextInt();
        return worldgenRandom.nextInt(5) != 0 ? false : !isNearVillage(context.chunkGenerator(), context.seed(), context.chunkPos());
    }

    private static boolean isNearVillage(ChunkGenerator chunkGenerator, long seed, ChunkPos chunkPos) {
        StructureFeatureConfiguration structureFeatureConfiguration = chunkGenerator.getSettings().getConfig(StructureFeature.VILLAGE);
        if (structureFeatureConfiguration == null) {
            return false;
        }

        int i = chunkPos.x;
        int j = chunkPos.z;

        for (int k = i - 10; k <= i + 10; k++) {
            for (int l = j - 10; l <= j + 10; l++) {
                ChunkPos chunkPos2 = StructureFeature.VILLAGE.getPotentialFeatureChunk(structureFeatureConfiguration, seed, k, l);
                if (k == chunkPos2.x && l == chunkPos2.z) {
                    return true;
                }
            }
        }

        return false;
    }
}

