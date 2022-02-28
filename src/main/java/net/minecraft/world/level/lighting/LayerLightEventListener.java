package net.minecraft.world.level.lighting;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.DataLayer;

public interface LayerLightEventListener extends LightEventListener {
    @Nullable
    DataLayer getDataLayerData(SectionPos sectionPos);

    int getLightValue(BlockPos levelPos);

    enum DummyLightLayerEventListener implements LayerLightEventListener {
        INSTANCE;

        @Nullable
        @Override
        public DataLayer getDataLayerData(SectionPos sectionPos) {
            return null;
        }

        @Override
        public int getLightValue(BlockPos levelPos) {
            return 0;
        }

        @Override
        public void checkBlock(BlockPos pos) {
        }

        @Override
        public void onBlockEmissionIncrease(BlockPos pos, int emissionLevel) {
        }

        @Override
        public boolean hasLightWork() {
            return false;
        }

        @Override
        public int runUpdates(int pos, boolean isQueueEmpty, boolean updateBlockLight) {
            return pos;
        }

        @Override
        public void updateSectionStatus(SectionPos pos, boolean isEmpty) {
        }

        @Override
        public void enableLightSources(ChunkPos chunkPos, boolean isQueueEmpty) {
        }
    }
}

