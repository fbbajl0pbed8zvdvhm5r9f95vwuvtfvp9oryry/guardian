package net.minecraft.entity.ai.pathing;

import net.minecraft.util.math.MathHelper;

public class PathNode {
    public final int posX;
    public final int posY;
    public final int posZ;
    private final int hashCode;
    int heapIndex = -1;
    float penalizedPathLength;
    float distanceToNearestTarget;
    float heapWeight;
    PathNode previous;
    public boolean visited = false;

    public PathNode(int var1, int var2, int var3) {
        this.posX = var1;
        this.posY = var2;
        this.posZ = var3;
        this.hashCode = hash(var1, var2, var3);
    }

    public static int hash(int var0, int var1, int var2) {
        return var1 & 0xFF | (var0 & 32767) << 8 | (var2 & 32767) << 24 | (var0 < 0 ? Integer.MIN_VALUE : 0) | (var2 < 0 ? 32768 : 0);
    }

    public float getDistance(PathNode var1) {
        float var2 = var1.posX - this.posX;
        float var3 = var1.posY - this.posY;
        float var4 = var1.posZ - this.posZ;
        return MathHelper.sqrt(var2 * var2 + var3 * var3 + var4 * var4);
    }

    public float getSquaredDistance(PathNode var1) {
        float var2 = var1.posX - this.posX;
        float var3 = var1.posY - this.posY;
        float var4 = var1.posZ - this.posZ;
        return var2 * var2 + var3 * var3 + var4 * var4;
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof PathNode)) {
            return false;
        }

        PathNode var2 = (PathNode)var1;
        return this.hashCode == var2.hashCode && this.posX == var2.posX && this.posY == var2.posY && this.posZ == var2.posZ;
    }

    @Override
    public int hashCode() {
        return this.hashCode;
    }

    public boolean isInHeap() {
        return this.heapIndex >= 0;
    }

    @Override
    public String toString() {
        return this.posX + ", " + this.posY + ", " + this.posZ;
    }
}

