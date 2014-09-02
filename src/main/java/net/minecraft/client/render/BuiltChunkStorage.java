package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.world.ChunkRenderFactory;
import net.minecraft.client.world.BuiltChunk;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BuiltChunkStorage {
    protected final WorldRenderer worldRenderer;
    protected final World world;
    protected int sizeY;
    protected int sizeX;
    protected int sizeZ;
    public BuiltChunk[] chunks;

    public BuiltChunkStorage(World var1, int var2, WorldRenderer var3, ChunkRenderFactory var4) {
        this.worldRenderer = var3;
        this.world = var1;
        this.setViewDistance(var2);
        this.createChunks(var4);
    }

    protected void createChunks(ChunkRenderFactory var1) {
        int var2 = this.sizeX * this.sizeY * this.sizeZ;
        this.chunks = new BuiltChunk[var2];
        int var3 = 0;

        for (int var4 = 0; var4 < this.sizeX; var4++) {
            for (int var5 = 0; var5 < this.sizeY; var5++) {
                for (int var6 = 0; var6 < this.sizeZ; var6++) {
                    int var7 = (var6 * this.sizeY + var5) * this.sizeX + var4;
                    BlockPos var8 = new BlockPos(var4 * 16, var5 * 16, var6 * 16);
                    this.chunks[var7] = var1.get(this.world, this.worldRenderer, var8, var3++);
                }
            }
        }
    }

    public void clear() {
        for (BuiltChunk var4 : this.chunks) {
            var4.delete();
        }
    }

    protected void setViewDistance(int var1) {
        int var2 = var1 * 2 + 1;
        this.sizeX = var2;
        this.sizeY = 16;
        this.sizeZ = var2;
    }

    public void updateCameraPosition(double var1, double var3) {
        int var5 = MathHelper.floor(var1) - 8;
        int var6 = MathHelper.floor(var3) - 8;
        int var7 = this.sizeX * 16;

        for (int var8 = 0; var8 < this.sizeX; var8++) {
            int var9 = this.method_9934(var5, var7, var8);

            for (int var10 = 0; var10 < this.sizeZ; var10++) {
                int var11 = this.method_9934(var6, var7, var10);

                for (int var12 = 0; var12 < this.sizeY; var12++) {
                    int var13 = var12 * 16;
                    BuiltChunk var14 = this.chunks[(var10 * this.sizeY + var12) * this.sizeX + var8];
                    BlockPos var15 = new BlockPos(var9, var13, var11);
                    if (!var15.equals(var14.getPos())) {
                        var14.method_10160(var15);
                    }
                }
            }
        }
    }

    private int method_9934(int var1, int var2, int var3) {
        int var4 = var3 * 16;
        int var5 = var4 - var1 + var2 / 2;
        if (var5 < 0) {
            var5 -= var2 - 1;
        }

        return var4 - var5 / var2 * var2;
    }

    public void scheduleRebuild(int var1, int var2, int var3, int var4, int var5, int var6) {
        int var7 = MathHelper.floorDiv(var1, 16);
        int var8 = MathHelper.floorDiv(var2, 16);
        int var9 = MathHelper.floorDiv(var3, 16);
        int var10 = MathHelper.floorDiv(var4, 16);
        int var11 = MathHelper.floorDiv(var5, 16);
        int var12 = MathHelper.floorDiv(var6, 16);

        for (int var13 = var7; var13 <= var10; var13++) {
            int var14 = var13 % this.sizeX;
            if (var14 < 0) {
                var14 += this.sizeX;
            }

            for (int var15 = var8; var15 <= var11; var15++) {
                int var16 = var15 % this.sizeY;
                if (var16 < 0) {
                    var16 += this.sizeY;
                }

                for (int var17 = var9; var17 <= var12; var17++) {
                    int var18 = var17 % this.sizeZ;
                    if (var18 < 0) {
                        var18 += this.sizeZ;
                    }

                    int var19 = (var18 * this.sizeY + var16) * this.sizeX + var14;
                    BuiltChunk var20 = this.chunks[var19];
                    var20.method_10162(true);
                }
            }
        }
    }

    protected BuiltChunk getRenderedChunk(BlockPos var1) {
        int var2 = MathHelper.floorDiv(var1.getX(), 16);
        int var3 = MathHelper.floorDiv(var1.getY(), 16);
        int var4 = MathHelper.floorDiv(var1.getZ(), 16);
        if (var3 >= 0 && var3 < this.sizeY) {
            var2 %= this.sizeX;
            if (var2 < 0) {
                var2 += this.sizeX;
            }

            var4 %= this.sizeZ;
            if (var4 < 0) {
                var4 += this.sizeZ;
            }

            int var5 = (var4 * this.sizeY + var3) * this.sizeX + var2;
            return this.chunks[var5];
        } else {
            return null;
        }
    }
}

