package net.minecraft.client.render.world;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DistanceChunkRendererSorter implements Comparator {
    int cameraX;
    int cameraZ;

    public DistanceChunkRendererSorter(int var1, int var2) {
        this.cameraX = var1;
        this.cameraZ = var2;
    }

    public int compare(ChunkRenderer var1, ChunkRenderer var2) {
        int var3 = var1.x - this.cameraX;
        int var4 = var1.z - this.cameraZ;
        int var5 = var2.x - this.cameraX;
        int var6 = var2.z - this.cameraZ;
        int var7 = var3 * var3 + var4 * var4;
        int var8 = var5 * var5 + var6 * var6;
        return ComparisonChain.start().compare(var8, var7).result();
    }
}

