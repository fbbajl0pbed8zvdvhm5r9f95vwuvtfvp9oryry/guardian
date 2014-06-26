package net.minecraft.util.math;

public class ChunkPos {
    public final int x;
    public final int z;

    public ChunkPos(int var1, int var2) {
        this.x = var1;
        this.z = var2;
    }

    public static long toLong(int var0, int var1) {
        return var0 & 4294967295L | (var1 & 4294967295L) << 32;
    }

    @Override
    public int hashCode() {
        int var1 = 1664525 * this.x + 1013904223;
        int var2 = 1664525 * (this.z ^ -559038737) + 1013904223;
        return var1 ^ var2;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof ChunkPos)) {
            return false;
        }

        ChunkPos var2 = (ChunkPos)var1;
        return this.x == var2.x && this.z == var2.z;
    }

    public int getCenterX() {
        return (this.x << 4) + 8;
    }

    public int getCenterZ() {
        return (this.z << 4) + 8;
    }

    public int getMinBlockPosX() {
        return this.x << 4;
    }

    public int getMinBlockPosZ() {
        return this.z << 4;
    }

    public int getMaxBlockPosX() {
        return (this.x << 4) + 15;
    }

    public int getMaxBlockPosZ() {
        return (this.z << 4) + 15;
    }

    public BlockPos getBlockPos(int var1, int var2, int var3) {
        return new BlockPos((this.x << 4) + var1, var2, (this.z << 4) + var3);
    }

    public BlockPos getCenterPos(int var1) {
        return new BlockPos(this.getCenterX(), var1, this.getCenterZ());
    }

    @Override
    public String toString() {
        return "[" + this.x + ", " + this.z + "]";
    }
}

