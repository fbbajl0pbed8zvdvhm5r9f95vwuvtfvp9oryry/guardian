package net.minecraft.client.renderer.chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

@Environment(EnvType.CLIENT)
public class RenderRegionCache {
    private final Long2ObjectMap<RenderRegionCache.ChunkInfo> chunkInfoCache = new Long2ObjectOpenHashMap<>();

    @Nullable
    public RenderChunkRegion createRegion(Level level, BlockPos start, BlockPos end, int padding) {
        int i = SectionPos.blockToSectionCoord(start.getX() - padding);
        int j = SectionPos.blockToSectionCoord(start.getZ() - padding);
        int k = SectionPos.blockToSectionCoord(end.getX() + padding);
        int l = SectionPos.blockToSectionCoord(end.getZ() + padding);
        RenderRegionCache.ChunkInfo[][] chunkInfos = new RenderRegionCache.ChunkInfo[k - i + 1][l - j + 1];

        for (int m = i; m <= k; m++) {
            for (int n = j; n <= l; n++) {
                chunkInfos[m - i][n - j] = this.chunkInfoCache
                    .computeIfAbsent(ChunkPos.asLong(m, n), lx -> new RenderRegionCache.ChunkInfo(level.getChunk(ChunkPos.getX(lx), ChunkPos.getZ(lx))));
            }
        }

        if (isAllEmpty(start, end, i, j, chunkInfos)) {
            return null;
        }

        RenderChunk[][] renderChunks = new RenderChunk[k - i + 1][l - j + 1];

        for (int o = i; o <= k; o++) {
            for (int p = j; p <= l; p++) {
                renderChunks[o - i][p - j] = chunkInfos[o - i][p - j].renderChunk();
            }
        }

        return new RenderChunkRegion(level, i, j, renderChunks);
    }

    private static boolean isAllEmpty(BlockPos start, BlockPos end, int startX, int startZ, RenderRegionCache.ChunkInfo[][] infos) {
        int i = SectionPos.blockToSectionCoord(start.getX());
        int j = SectionPos.blockToSectionCoord(start.getZ());
        int k = SectionPos.blockToSectionCoord(end.getX());
        int l = SectionPos.blockToSectionCoord(end.getZ());

        for (int m = i; m <= k; m++) {
            for (int n = j; n <= l; n++) {
                LevelChunk levelChunk = infos[m - startX][n - startZ].chunk();
                if (!levelChunk.isYSpaceEmpty(start.getY(), end.getY())) {
                    return false;
                }
            }
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    static final class ChunkInfo {
        private final LevelChunk chunk;
        @Nullable
        private RenderChunk renderChunk;

        ChunkInfo(LevelChunk chunk) {
            this.chunk = chunk;
        }

        public LevelChunk chunk() {
            return this.chunk;
        }

        public RenderChunk renderChunk() {
            if (this.renderChunk == null) {
                this.renderChunk = new RenderChunk(this.chunk);
            }

            return this.renderChunk;
        }
    }
}

