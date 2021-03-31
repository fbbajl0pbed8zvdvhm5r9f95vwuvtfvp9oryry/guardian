package net.minecraft.world.level.lighting;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.DataLayer;

public interface LayerLightEventListener extends LightEventListener {
    @Nullable
    DataLayer getDataLayerData(SectionPos var1);

    int getLightValue(BlockPos var1);

    public static enum DummyLightLayerEventListener implements LayerLightEventListener {
        INSTANCE;

        @Nullable
        public DataLayer getDataLayerData(SectionPos sectionPos) {
            return null;
        }

        public int getLightValue(BlockPos blockPos) {
            return 0;
        }

        public void checkBlock(BlockPos blockPos) {
        }

        public void onBlockEmissionIncrease(BlockPos blockPos, int i) {
        }

        public boolean hasLightWork() {
            return false;
        }

        public int runUpdates(int i, boolean bl, boolean bl2) {
            return i;
        }

        public void updateSectionStatus(SectionPos sectionPos, boolean bl) {
        }

        public void enableLightSources(ChunkPos chunkPos, boolean bl) {
        }
    }
}

