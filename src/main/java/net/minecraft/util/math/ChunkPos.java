package net.minecraft.util.math;

public class ChunkPos {
    public final int x;
    public final int z;

    public ChunkPos(int i, int j) {
        this.x = i;
        this.z = j;
    }

    public static long getIdFromCoords(int x, int z) {
        return x & 4294967295L | (z & 4294967295L) << 32;
    }

    @Override
    public int hashCode() {
        int i = 1664525 * this.x + 1013904223;
        int j = 1664525 * (this.z ^ -559038737) + 1013904223;
        return i ^ j;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof ChunkPos)) {
            return false;
        }

        ChunkPos chunkPos = (ChunkPos)obj;
        return this.x == chunkPos.x && this.z == chunkPos.z;
    }

    public int getCenterX() {
        return (this.x << 4) + 8;
    }

    public int getCenterZ() {
        return (this.z << 4) + 8;
    }

    public int getActualX() {
        return this.x << 4;
    }

    public int getActualZ() {
        return this.z << 4;
    }

    public int getOppositeX() {
        return (this.x << 4) + 15;
    }

    public int getOppositeZ() {
        return (this.z << 4) + 15;
    }

    public BlockPos toBlockPos(int offsetX, int y, int offsetZ) {
        return new BlockPos((this.x << 4) + offsetX, y, (this.z << 4) + offsetZ);
    }

    public BlockPos toBlockPos(int y) {
        return new BlockPos(this.getCenterX(), y, this.getCenterZ());
    }

    @Override
    public String toString() {
        return "[" + this.x + ", " + this.z + "]";
    }
}

