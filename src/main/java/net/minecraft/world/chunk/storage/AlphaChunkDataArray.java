package net.minecraft.world.chunk.storage;

public class AlphaChunkDataArray {
    public final byte[] data;
    private final int zBitOffset;
    private final int xBitOffset;

    public AlphaChunkDataArray(byte[] bs, int i) {
        this.data = bs;
        this.zBitOffset = i;
        this.xBitOffset = i + 4;
    }

    public int get(int i, int j, int k) {
        int l = i << this.xBitOffset | k << this.zBitOffset | j;
        int m = l >> 1;
        int n = l & 1;
        return n == 0 ? this.data[m] & 15 : this.data[m] >> 4 & 15;
    }
}

