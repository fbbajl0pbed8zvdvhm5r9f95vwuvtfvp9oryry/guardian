package net.minecraft.util.math;

public class ChunkPos {
    public static final long INVALID = toLong(1875016, 1875016);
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

    public int getRegionX() {
        return this.x >> 5;
    }

    public int getRegionZ() {
        return this.z >> 5;
    }

    public int getRegionLocalX() {
        return this.x & 31;
    }

    public int getRegionLocalZ() {
        return this.z & 31;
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

