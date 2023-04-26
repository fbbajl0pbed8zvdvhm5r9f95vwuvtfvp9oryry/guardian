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

        public boolean hasLightWork() {
            return false;
        }

        public int runLightUpdates() {
            return 0;
        }

        public void updateSectionStatus(SectionPos sectionPos, boolean bl) {
        }

        public void setLightEnabled(ChunkPos chunkPos, boolean bl) {
        }

        public void propagateLightSources(ChunkPos chunkPos) {
        }
    }
}

