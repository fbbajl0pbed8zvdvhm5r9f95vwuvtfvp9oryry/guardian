package net.minecraft.util.math;

import net.minecraft.entity.Entity;

public class ChunkPos {
    public final int x;
    public final int z;

    public ChunkPos(int i, int j) {
        this.x = i;
        this.z = j;
    }

    public ChunkPos(BlockPos blockPos) {
        this.x = blockPos.getX() >> 4;
        this.z = blockPos.getZ() >> 4;
    }

    public ChunkPos(long l) {
        this.x = (int)l;
        this.z = (int)(l >> 32);
    }

    public long toLong() {
        return toLong(this.x, this.z);
    }

    public static long toLong(int i, int j) {
        return i & 4294967295L | (j & 4294967295L) << 32;
    }

    public static int getX(long l) {
        return (int)(l & 4294967295L);
    }

    public static int getZ(long l) {
        return (int)(l >>> 32 & 4294967295L);
    }

    @Override
    public int hashCode() {
        int i = 1664525 * this.x + 1013904223;
        int j = 1664525 * (this.z ^ -559038737) + 1013904223;
        return i ^ j;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof ChunkPos)) {
            return false;
        }

        ChunkPos chunkPos = (ChunkPos)object;
        return this.x == chunkPos.x && this.z == chunkPos.z;
    }

    public double squaredDistanceTo(Entity entity) {
        double d = this.x * 16 + 8;
        double e = this.z * 16 + 8;
        double f = d - entity.x;
        double g = e - entity.z;
        return f * f + g * g;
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

    public BlockPos getBlockPos(int i, int j, int k) {
        return new BlockPos((this.x << 4) + i, j, (this.z << 4) + k);
    }

    @Override
    public String toString() {
        return "[" + this.x + ", " + this.z + "]";
    }

    public BlockPos getBlockPos() {
        return new BlockPos(this.x << 4, 0, this.z << 4);
    }
}

