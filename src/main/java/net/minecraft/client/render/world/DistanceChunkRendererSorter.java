package net.minecraft.client.render.world;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class DistanceChunkRendererSorter implements Comparator {
    int cameraX;
    int cameraZ;

    public DistanceChunkRendererSorter(int var1, int var2) {
        this.cameraX = var1;
        this.cameraZ = var2;
    }

    public int compare(ChunkRenderer var1, ChunkRenderer var2) {
        BlockPos var3 = var1.getOrigin();
        int var4 = var3.getX() - this.cameraX;
        int var5 = var3.getZ() - this.cameraZ;
        BlockPos var6 = var1.getOrigin();
        int var7 = var6.getX() - this.cameraX;
        int var8 = var6.getZ() - this.cameraZ;
        int var9 = var4 * var4 + var5 * var5;
        int var10 = var7 * var7 + var8 * var8;
        return ComparisonChain.start().compare(var10, var9).result();
    }
}

