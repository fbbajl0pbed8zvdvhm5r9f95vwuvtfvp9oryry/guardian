package net.minecraft.world.chunk.storage;

public class AlphaChunkDataArray {
    public final byte[] data;
    private final int zBitOffset;
    private final int xBitOffset;

    public AlphaChunkDataArray(byte[] var1, int var2) {
        this.data = var1;
        this.zBitOffset = var2;
        this.xBitOffset = var2 + 4;
    }

    public int get(int var1, int var2, int var3) {
        int var4 = var1 << this.xBitOffset | var3 << this.zBitOffset | var2;
        int var5 = var4 >> 1;
        int var6 = var4 & 1;
        return var6 == 0 ? this.data[var5] & 15 : this.data[var5] >> 4 & 15;
    }
}

