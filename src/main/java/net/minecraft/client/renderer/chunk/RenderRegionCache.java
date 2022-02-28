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
    public RenderChunkRegion createRegion(Level level, BlockPos start, BlockPos end, int i) {
        int j = SectionPos.blockToSectionCoord(start.getX() - i);
        int k = SectionPos.blockToSectionCoord(start.getZ() - i);
        int l = SectionPos.blockToSectionCoord(end.getX() + i);
        int m = SectionPos.blockToSectionCoord(end.getZ() + i);
        RenderRegionCache.ChunkInfo[][] chunkInfos = new RenderRegionCache.ChunkInfo[l - j + 1][m - k + 1];

        for (int n = j; n <= l; n++) {
            for (int o = k; o <= m; o++) {
                chunkInfos[n - j][o - k] = this.chunkInfoCache
                    .computeIfAbsent(ChunkPos.asLong(n, o), lx -> new RenderRegionCache.ChunkInfo(level.getChunk(ChunkPos.getX(lx), ChunkPos.getZ(lx))));
            }
        }

        if (isAllEmpty(start, end, j, k, chunkInfos)) {
            return null;
        }

        RenderChunk[][] renderChunks = new RenderChunk[l - j + 1][m - k + 1];

        for (int p = j; p <= l; p++) {
            for (int q = k; q <= m; q++) {
                renderChunks[p - j][q - k] = chunkInfos[p - j][q - k].renderChunk();
            }
        }

        return new RenderChunkRegion(level, j, k, renderChunks);
    }

    private static boolean isAllEmpty(BlockPos start, BlockPos end, int i, int j, RenderRegionCache.ChunkInfo[][] infos) {
        int k = SectionPos.blockToSectionCoord(start.getX());
        int l = SectionPos.blockToSectionCoord(start.getZ());
        int m = SectionPos.blockToSectionCoord(end.getX());
        int n = SectionPos.blockToSectionCoord(end.getZ());

        for (int o = k; o <= m; o++) {
            for (int p = l; p <= n; p++) {
                LevelChunk levelChunk = infos[o - i][p - j].chunk();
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

