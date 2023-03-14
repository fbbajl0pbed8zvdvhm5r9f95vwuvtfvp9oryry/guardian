package net.minecraft.world.level.lighting;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

public class LevelLightEngine implements LightEventListener {
    public static final int MAX_SOURCE_LEVEL = 15;
    public static final int LIGHT_SECTION_PADDING = 1;
    protected final LevelHeightAccessor levelHeightAccessor;
    @Nullable
    private final LayerLightEngine<?, ?> blockEngine;
    @Nullable
    private final LayerLightEngine<?, ?> skyEngine;

    public LevelLightEngine(LightChunkGetter lightChunkGetter, boolean bl, boolean bl2) {
        this.levelHeightAccessor = lightChunkGetter.getLevel();
        this.blockEngine = bl ? new BlockLightEngine(lightChunkGetter) : null;
        this.skyEngine = bl2 ? new SkyLightEngine(lightChunkGetter) : null;
    }

    @Override
    public void checkBlock(BlockPos pos) {
        if (this.blockEngine != null) {
            this.blockEngine.checkBlock(pos);
        }

        if (this.skyEngine != null) {
            this.skyEngine.checkBlock(pos);
        }
    }

    @Override
    public void onBlockEmissionIncrease(BlockPos pos, int emissionLevel) {
        if (this.blockEngine != null) {
            this.blockEngine.onBlockEmissionIncrease(pos, emissionLevel);
        }
    }

    @Override
    public boolean hasLightWork() {
        return this.skyEngine != null && this.skyEngine.hasLightWork() ? true : this.blockEngine != null && this.blockEngine.hasLightWork();
    }

    @Override
    public int runUpdates(int pos, boolean isQueueEmpty, boolean updateBlockLight) {
        if (this.blockEngine != null && this.skyEngine != null) {
            int i = pos / 2;
            int j = this.blockEngine.runUpdates(i, isQueueEmpty, updateBlockLight);
            int k = pos - i + j;
            int l = this.skyEngine.runUpdates(k, isQueueEmpty, updateBlockLight);
            return j == 0 && l > 0 ? this.blockEngine.runUpdates(l, isQueueEmpty, updateBlockLight) : l;
        } else if (this.blockEngine != null) {
            return this.blockEngine.runUpdates(pos, isQueueEmpty, updateBlockLight);
        } else {
            return this.skyEngine != null ? this.skyEngine.runUpdates(pos, isQueueEmpty, updateBlockLight) : pos;
        }
    }

    @Override
    public void updateSectionStatus(SectionPos pos, boolean isEmpty) {
        if (this.blockEngine != null) {
            this.blockEngine.updateSectionStatus(pos, isEmpty);
        }

        if (this.skyEngine != null) {
            this.skyEngine.updateSectionStatus(pos, isEmpty);
        }
    }

    @Override
    public void enableLightSources(ChunkPos chunkPos, boolean isQueueEmpty) {
        if (this.blockEngine != null) {
            this.blockEngine.enableLightSources(chunkPos, isQueueEmpty);
        }

        if (this.skyEngine != null) {
            this.skyEngine.enableLightSources(chunkPos, isQueueEmpty);
        }
    }

    public LayerLightEventListener getLayerListener(LightLayer type) {
        if (type == LightLayer.BLOCK) {
            return this.blockEngine == null ? LayerLightEventListener.DummyLightLayerEventListener.INSTANCE : this.blockEngine;
        } else {
            return this.skyEngine == null ? LayerLightEventListener.DummyLightLayerEventListener.INSTANCE : this.skyEngine;
        }
    }

    public String getDebugData(LightLayer lightLayer, SectionPos sectionPos) {
        if (lightLayer == LightLayer.BLOCK) {
            if (this.blockEngine != null) {
                return this.blockEngine.getDebugData(sectionPos.asLong());
            }
        } else if (this.skyEngine != null) {
            return this.skyEngine.getDebugData(sectionPos.asLong());
        }

        return "n/a";
    }

    public void queueSectionData(LightLayer type, SectionPos pos, @Nullable DataLayer array, boolean isQueueEmpty) {
        if (type == LightLayer.BLOCK) {
            if (this.blockEngine != null) {
                this.blockEngine.queueSectionData(pos.asLong(), array, isQueueEmpty);
            }
        } else if (this.skyEngine != null) {
            this.skyEngine.queueSectionData(pos.asLong(), array, isQueueEmpty);
        }
    }

    public void retainData(ChunkPos pos, boolean retain) {
        if (this.blockEngine != null) {
            this.blockEngine.retainData(pos, retain);
        }

        if (this.skyEngine != null) {
            this.skyEngine.retainData(pos, retain);
        }
    }

    public int getRawBrightness(BlockPos blockPos, int amount) {
        int i = this.skyEngine == null ? 0 : this.skyEngine.getLightValue(blockPos) - amount;
        int j = this.blockEngine == null ? 0 : this.blockEngine.getLightValue(blockPos);
        return Math.max(j, i);
    }

    public int getLightSectionCount() {
        return this.levelHeightAccessor.getSectionsCount() + 2;
    }

    public int getMinLightSection() {
        return this.levelHeightAccessor.getMinSection() - 1;
    }

    public int getMaxLightSection() {
        return this.getMinLightSection() + this.getLightSectionCount();
    }
}

