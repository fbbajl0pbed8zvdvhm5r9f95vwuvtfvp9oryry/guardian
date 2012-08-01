package net.minecraft.util.math;

public class ChunkPos {
    public final int x;
    public final int z;

    public ChunkPos(int var1, int var2) {
        this.x = var1;
        this.z = var2;
    }

    public static long getIdFromCoords(int var0, int var1) {
        return var0 & 4294967295L | (var1 & 4294967295L) << 32;
    }

    @Override
    public int hashCode() {
        long var1 = getIdFromCoords(this.x, this.z);
        int var3 = (int)var1;
        int var4 = (int)(var1 >> 32);
        return var3 ^ var4;
    }

    @Override
    public boolean equals(Object var1) {
        ChunkPos var2 = (ChunkPos)var1;
        return var2.x == this.x && var2.z == this.z;
    }

    public int getCenterX() {
        return (this.x << 4) + 8;
    }

    public int getCenterZ() {
        return (this.z << 4) + 8;
    }

    public Vec3i getCenter(int var1) {
        return new Vec3i(this.getCenterX(), var1, this.getCenterZ());
    }

    @Override
    public String toString() {
        return "[" + this.x + ", " + this.z + "]";
    }
}

