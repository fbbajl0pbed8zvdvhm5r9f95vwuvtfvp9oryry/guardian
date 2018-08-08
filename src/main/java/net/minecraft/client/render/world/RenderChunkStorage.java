package net.minecraft.client.render.world;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class RenderChunkStorage {
    protected final WorldRenderer renderer;
    protected final World world;
    protected int sizeY;
    protected int sizeX;
    protected int sizeZ;
    public RenderChunk[] chunks;

    public RenderChunkStorage(World world, int i, WorldRenderer worldRenderer, RenderChunkFactory renderChunkFactory) {
        this.renderer = worldRenderer;
        this.world = world;
        this.setViewDistance(i);
        this.setFactory(renderChunkFactory);
    }

    protected void setFactory(RenderChunkFactory renderChunkFactory) {
        int i = this.sizeX * this.sizeY * this.sizeZ;
        this.chunks = new RenderChunk[i];

        for (int j = 0; j < this.sizeX; j++) {
            for (int k = 0; k < this.sizeY; k++) {
                for (int l = 0; l < this.sizeZ; l++) {
                    int m = this.index(j, k, l);
                    this.chunks[m] = renderChunkFactory.createChunk(this.world, this.renderer);
                    this.chunks[m].setOrigin(j * 16, k * 16, l * 16);
                }
            }
        }
    }

    public void releaseBuffers() {
        for (RenderChunk renderChunk : this.chunks) {
            renderChunk.delete();
        }
    }

    private int index(int i, int j, int k) {
        return (k * this.sizeY + j) * this.sizeX + i;
    }

    protected void setViewDistance(int i) {
        int j = i * 2 + 1;
        this.sizeX = j;
        this.sizeY = 16;
        this.sizeZ = j;
    }

    public void updateCameraPos(double d, double e) {
        int i = MathHelper.floor(d) - 8;
        int j = MathHelper.floor(e) - 8;
        int k = this.sizeX * 16;

        for (int l = 0; l < this.sizeX; l++) {
            int m = this.coordinate(i, k, l);

            for (int n = 0; n < this.sizeZ; n++) {
                int o = this.coordinate(j, k, n);

                for (int p = 0; p < this.sizeY; p++) {
                    int q = p * 16;
                    RenderChunk renderChunk = this.chunks[this.index(l, p, n)];
                    renderChunk.setOrigin(m, q, o);
                }
            }
        }
    }

    private int coordinate(int i, int j, int k) {
        int l = k * 16;
        int m = l - i + j / 2;
        if (m < 0) {
            m -= j - 1;
        }

        return l - m / j * j;
    }

    public void setDirty(int i, int j, int k, int l, int m, int n, boolean bl) {
        int o = MathHelper.floorDiv(i, 16);
        int p = MathHelper.floorDiv(j, 16);
        int q = MathHelper.floorDiv(k, 16);
        int r = MathHelper.floorDiv(l, 16);
        int s = MathHelper.floorDiv(m, 16);
        int t = MathHelper.floorDiv(n, 16);

        for (int u = o; u <= r; u++) {
            int v = MathHelper.floorMod(u, this.sizeX);

            for (int w = p; w <= s; w++) {
                int x = MathHelper.floorMod(w, this.sizeY);

                for (int y = q; y <= t; y++) {
                    int z = MathHelper.floorMod(y, this.sizeZ);
                    RenderChunk renderChunk = this.chunks[this.index(v, x, z)];
                    renderChunk.setDirty(bl);
                }
            }
        }
    }

    @Nullable
    protected RenderChunk getChunk(BlockPos blockPos) {
        int i = MathHelper.floorDiv(blockPos.getX(), 16);
        int j = MathHelper.floorDiv(blockPos.getY(), 16);
        int k = MathHelper.floorDiv(blockPos.getZ(), 16);
        if (j >= 0 && j < this.sizeY) {
            i = MathHelper.floorMod(i, this.sizeX);
            k = MathHelper.floorMod(k, this.sizeZ);
            return this.chunks[this.index(i, j, k)];
        } else {
            return null;
        }
    }
}

