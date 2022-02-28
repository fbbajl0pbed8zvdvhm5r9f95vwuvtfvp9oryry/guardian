package net.minecraft.world.level.levelgen.structure;

import java.util.Random;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;

@FunctionalInterface
public interface PostPlacementProcessor {
    PostPlacementProcessor NONE = (worldGenLevel, structureFeatureManager, chunkGenerator, random, boundingBox, chunkPos, piecesContainer) -> {};

    void afterPlace(
        WorldGenLevel level,
        StructureFeatureManager manager,
        ChunkGenerator generator,
        Random random,
        BoundingBox boundingBox,
        ChunkPos chunkPos,
        PiecesContainer container
    );
}

