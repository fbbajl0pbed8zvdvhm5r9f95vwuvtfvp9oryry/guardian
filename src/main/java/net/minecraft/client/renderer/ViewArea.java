package net.minecraft.client.renderer;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

@Environment(EnvType.CLIENT)
public class ViewArea {
    protected final LevelRenderer levelRenderer;
    protected final Level level;
    protected int chunkGridSizeY;
    protected int chunkGridSizeX;
    protected int chunkGridSizeZ;
    public ChunkRenderDispatcher.RenderChunk[] chunks;

    public ViewArea(ChunkRenderDispatcher chunkRenderDispatcher, Level level, int viewDistance, LevelRenderer levelRenderer) {
        this.levelRenderer = levelRenderer;
        this.level = level;
        this.setViewDistance(viewDistance);
        this.createChunks(chunkRenderDispatcher);
    }

    protected void createChunks(ChunkRenderDispatcher renderChunkFactory) {
        if (!Minecraft.getInstance().isSameThread()) {
            throw new IllegalStateException("createChunks called from wrong thread: " + Thread.currentThread().getName());
        }

        int i = this.chunkGridSizeX * this.chunkGridSizeY * this.chunkGridSizeZ;
        this.chunks = new ChunkRenderDispatcher.RenderChunk[i];

        for (int j = 0; j < this.chunkGridSizeX; j++) {
            for (int k = 0; k < this.chunkGridSizeY; k++) {
                for (int l = 0; l < this.chunkGridSizeZ; l++) {
                    int m = this.getChunkIndex(j, k, l);
                    this.chunks[m] = renderChunkFactory.new RenderChunk(m, j * 16, k * 16, l * 16);
                }
            }
        }
    }

    public void releaseAllBuffers() {
        for (ChunkRenderDispatcher.RenderChunk renderChunk : this.chunks) {
            renderChunk.releaseBuffers();
        }
    }

    private int getChunkIndex(int x, int y, int z) {
        return (z * this.chunkGridSizeY + y) * this.chunkGridSizeX + x;
    }

    protected void setViewDistance(int renderDistanceChunks) {
        int i = renderDistanceChunks * 2 + 1;
        this.chunkGridSizeX = i;
        this.chunkGridSizeY = this.level.getSectionsCount();
        this.chunkGridSizeZ = i;
    }

    public void repositionCamera(double viewEntityX, double viewEntityZ) {
        int i = Mth.ceil(viewEntityX);
        int j = Mth.ceil(viewEntityZ);

        for (int k = 0; k < this.chunkGridSizeX; k++) {
            int l = this.chunkGridSizeX * 16;
            int m = i - 8 - l / 2;
            int n = m + Math.floorMod(k * 16 - m, l);

            for (int o = 0; o < this.chunkGridSizeZ; o++) {
                int p = this.chunkGridSizeZ * 16;
                int q = j - 8 - p / 2;
                int r = q + Math.floorMod(o * 16 - q, p);

                for (int s = 0; s < this.chunkGridSizeY; s++) {
                    int t = this.level.getMinBuildHeight() + s * 16;
                    ChunkRenderDispatcher.RenderChunk renderChunk = this.chunks[this.getChunkIndex(k, s, o)];
                    BlockPos blockPos = renderChunk.getOrigin();
                    if (n != blockPos.getX() || t != blockPos.getY() || r != blockPos.getZ()) {
                        renderChunk.setOrigin(n, t, r);
                    }
                }
            }
        }
    }

    public void setDirty(int sectionX, int sectionY, int sectionZ, boolean reRenderOnMainThread) {
        int i = Math.floorMod(sectionX, this.chunkGridSizeX);
        int j = Math.floorMod(sectionY - this.level.getMinSection(), this.chunkGridSizeY);
        int k = Math.floorMod(sectionZ, this.chunkGridSizeZ);
        ChunkRenderDispatcher.RenderChunk renderChunk = this.chunks[this.getChunkIndex(i, j, k)];
        renderChunk.setDirty(reRenderOnMainThread);
    }

    @Nullable
    protected ChunkRenderDispatcher.RenderChunk getRenderChunkAt(BlockPos pos) {
        int i = Mth.intFloorDiv(pos.getX(), 16);
        int j = Mth.intFloorDiv(pos.getY() - this.level.getMinBuildHeight(), 16);
        int k = Mth.intFloorDiv(pos.getZ(), 16);
        if (j >= 0 && j < this.chunkGridSizeY) {
            i = Mth.positiveModulo(i, this.chunkGridSizeX);
            k = Mth.positiveModulo(k, this.chunkGridSizeZ);
            return this.chunks[this.getChunkIndex(i, j, k)];
        } else {
            return null;
        }
    }
}

