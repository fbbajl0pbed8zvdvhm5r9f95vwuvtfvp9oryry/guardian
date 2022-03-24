package net.minecraft.server.level;

import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;

public record ColumnPos(int x, int z) {
    private static final long COORD_BITS = 32L;
    private static final long COORD_MASK = 4294967295L;

    public ColumnPos(int i, int j) {
        this.x = i;
        this.z = j;
    }

    public ChunkPos toChunkPos() {
        return new ChunkPos(SectionPos.blockToSectionCoord(this.x), SectionPos.blockToSectionCoord(this.z));
    }

    public long toLong() {
        return asLong(this.x, this.z);
    }

    public static long asLong(int i, int j) {
        return (long)i & 4294967295L | ((long)j & 4294967295L) << 32;
    }

    public static int getX(long l) {
        return (int)(l & 4294967295L);
    }

    public static int getZ(long l) {
        return (int)(l >>> 32 & 4294967295L);
    }

    public String toString() {
        return "[" + this.x + ", " + this.z + "]";
    }

    public int hashCode() {
        return ChunkPos.hash(this.x, this.z);
    }

    public int x() {
        return this.x;
    }

    public int z() {
        return this.z;
    }
}

