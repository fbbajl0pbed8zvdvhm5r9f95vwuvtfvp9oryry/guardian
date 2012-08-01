package net.minecraft.entity.ai.pathing;

import net.minecraft.util.math.MathHelper;

public class PathNode {
    public final int x;
    public final int y;
    public final int z;
    private final int hash;
    int heapIndex = -1;
    float distanceFromStart;
    float distanceToTarget;
    float weight;
    PathNode prev;
    public boolean visited = false;

    public PathNode(int var1, int var2, int var3) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.hash = hash(var1, var2, var3);
    }

    public static int hash(int var0, int var1, int var2) {
        return var1 & 0xFF | (var0 & 32767) << 8 | (var2 & 32767) << 24 | (var0 < 0 ? Integer.MIN_VALUE : 0) | (var2 < 0 ? 32768 : 0);
    }

    public float distanceTo(PathNode var1) {
        float var2 = var1.x - this.x;
        float var3 = var1.y - this.y;
        float var4 = var1.z - this.z;
        return MathHelper.sqrt(var2 * var2 + var3 * var3 + var4 * var4);
    }

    public float squaredDistanceTo(PathNode var1) {
        float var2 = var1.x - this.x;
        float var3 = var1.y - this.y;
        float var4 = var1.z - this.z;
        return var2 * var2 + var3 * var3 + var4 * var4;
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof PathNode)) {
            return false;
        }

        PathNode var2 = (PathNode)var1;
        return this.hash == var2.hash && this.x == var2.x && this.y == var2.y && this.z == var2.z;
    }

    @Override
    public int hashCode() {
        return this.hash;
    }

    public boolean isInHeap() {
        return this.heapIndex >= 0;
    }

    @Override
    public String toString() {
        return this.x + ", " + this.y + ", " + this.z;
    }
}

