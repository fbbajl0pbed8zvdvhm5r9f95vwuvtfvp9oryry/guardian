package net.minecraft.world.level;

import java.util.Spliterators.AbstractSpliterator;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;

public class ChunkPos {
    /**
     * Value representing an absent or invalid chunkpos
     */
    public static final long INVALID_CHUNK_POS = asLong(1875016, 1875016);
    public final int x;
    public final int z;

    public ChunkPos(int x, int y) {
        this.x = x;
        this.z = y;
    }

    public ChunkPos(BlockPos pos) {
        this.x = pos.getX() >> 4;
        this.z = pos.getZ() >> 4;
    }

    public ChunkPos(long l) {
        this.x = (int)l;
        this.z = (int)(l >> 32);
    }

    public long toLong() {
        return asLong(this.x, this.z);
    }

    /**
     * Converts the chunk coordinate pair to a long
     */
    public static long asLong(int x, int z) {
        return x & 4294967295L | (z & 4294967295L) << 32;
    }

    public static int getX(long chunkAsLong) {
        return (int)(chunkAsLong & 4294967295L);
    }

    public static int getZ(long chunkAsLong) {
        return (int)(chunkAsLong >>> 32 & 4294967295L);
    }

    @Override
    public int hashCode() {
        int i = 1664525 * this.x + 1013904223;
        int j = 1664525 * (this.z ^ -559038737) + 1013904223;
        return i ^ j;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof ChunkPos)) {
            return false;
        }

        ChunkPos chunkPos = (ChunkPos)other;
        return this.x == chunkPos.x && this.z == chunkPos.z;
    }

    /**
     * Get the first world X coordinate that belongs to this Chunk
     */
    public int getMinBlockX() {
        return this.x << 4;
    }

    /**
     * Get the first world Z coordinate that belongs to this Chunk
     */
    public int getMinBlockZ() {
        return this.z << 4;
    }

    /**
     * Get the last world X coordinate that belongs to this Chunk
     */
    public int getMaxBlockX() {
        return (this.x << 4) + 15;
    }

    /**
     * Get the last world Z coordinate that belongs to this Chunk
     */
    public int getMaxBlockZ() {
        return (this.z << 4) + 15;
    }

    /**
     * Gets the x-coordinate of the region file containing this chunk.
     */
    public int getRegionX() {
        return this.x >> 5;
    }

    /**
     * Gets the z-coordinate of the region file containing this chunk.
     */
    public int getRegionZ() {
        return this.z >> 5;
    }

    /**
     * Gets the x-coordinate of this chunk within the region file that contains it.
     */
    public int getRegionLocalX() {
        return this.x & 31;
    }

    /**
     * Gets the z-coordinate of this chunk within the region file that contains it.
     */
    public int getRegionLocalZ() {
        return this.z & 31;
    }

    @Override
    public String toString() {
        return "[" + this.x + ", " + this.z + "]";
    }

    public BlockPos getWorldPosition() {
        return new BlockPos(this.getMinBlockX(), 0, this.getMinBlockZ());
    }

    public int getChessboardDistance(ChunkPos chunkPos) {
        return Math.max(Math.abs(this.x - chunkPos.x), Math.abs(this.z - chunkPos.z));
    }

    public static Stream<ChunkPos> rangeClosed(ChunkPos center, int radius) {
        return rangeClosed(new ChunkPos(center.x - radius, center.z - radius), new ChunkPos(center.x + radius, center.z + radius));
    }

    public static Stream<ChunkPos> rangeClosed(final ChunkPos start, final ChunkPos end) {
        int i = Math.abs(start.x - end.x) + 1;
        int j = Math.abs(start.z - end.z) + 1;
        final int k = start.x < end.x ? 1 : -1;
        final int l = start.z < end.z ? 1 : -1;
        return StreamSupport.stream(new AbstractSpliterator<ChunkPos>(i * j, 64) {
            @Nullable
            private ChunkPos pos;

            @Override
            public boolean tryAdvance(Consumer<? super ChunkPos> consumer) {
                if (this.pos == null) {
                    this.pos = start;
                } else {
                    int ix = this.pos.x;
                    int jx = this.pos.z;
                    if (ix == end.x) {
                        if (jx == end.z) {
                            return false;
                        }

                        this.pos = new ChunkPos(start.x, jx + l);
                    } else {
                        this.pos = new ChunkPos(ix + k, jx);
                    }
                }

                consumer.accept(this.pos);
                return true;
            }
        }, false);
    }
}

