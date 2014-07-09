package net.minecraft.client.render.world;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class DistanceChunkSorter implements Comparator {
    private double cameraX;
    private double cameraY;
    private double cameraZ;

    public DistanceChunkSorter(Entity var1) {
        this.cameraX = -var1.x;
        this.cameraY = -var1.y;
        this.cameraZ = -var1.z;
    }

    public int compare(RenderChunk var1, RenderChunk var2) {
        BlockPos var3 = var1.getCenter();
        double var4 = var3.getX() + this.cameraX;
        double var6 = var3.getY() + this.cameraY;
        double var8 = var3.getZ() + this.cameraZ;
        BlockPos var10 = var2.getCenter();
        double var11 = var10.getX() + this.cameraX;
        double var13 = var10.getY() + this.cameraY;
        double var15 = var10.getZ() + this.cameraZ;
        return (int)((var4 * var4 + var6 * var6 + var8 * var8 - (var11 * var11 + var13 * var13 + var15 * var15)) * 1024.0);
    }
}

