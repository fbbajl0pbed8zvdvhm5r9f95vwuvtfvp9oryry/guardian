package net.minecraft.world.level.lighting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;

public interface LightEventListener {
    void checkBlock(BlockPos pos);

    void onBlockEmissionIncrease(BlockPos pos, int emissionLevel);

    boolean hasLightWork();

    int runUpdates(int pos, boolean isQueueEmpty, boolean updateBlockLight);

    default void updateSectionStatus(BlockPos pos, boolean isQueueEmpty) {
        this.updateSectionStatus(SectionPos.of(pos), isQueueEmpty);
    }

    void updateSectionStatus(SectionPos pos, boolean isQueueEmpty);

    void enableLightSources(ChunkPos chunkPos, boolean isQueueEmpty);
}

