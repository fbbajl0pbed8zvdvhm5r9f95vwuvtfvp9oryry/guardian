package net.minecraft.client.render.world;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class DistanceChunkSorter implements Comparator<RenderChunk> {
    private double cameraX;
    private double cameraY;
    private double cameraZ;

    public DistanceChunkSorter(Entity var1) {
        this.cameraX = -var1.x;
        this.cameraY = -var1.y;
        this.cameraZ = -var1.z;
    }

    public int compare(RenderChunk var1, RenderChunk var2) {
        double var3 = var1.centerX + this.cameraX;
        double var5 = var1.centerY + this.cameraY;
        double var7 = var1.centerZ + this.cameraZ;
        double var9 = var2.centerX + this.cameraX;
        double var11 = var2.centerY + this.cameraY;
        double var13 = var2.centerZ + this.cameraZ;
        return (int)((var3 * var3 + var5 * var5 + var7 * var7 - (var9 * var9 + var11 * var11 + var13 * var13)) * 1024.0);
    }
}

