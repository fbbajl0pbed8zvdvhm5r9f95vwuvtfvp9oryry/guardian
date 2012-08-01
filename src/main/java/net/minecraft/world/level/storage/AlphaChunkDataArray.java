package net.minecraft.world.level.storage;

public class AlphaChunkDataArray {
    public final byte[] data;
    private final int zOffset;
    private final int xOffset;

    public AlphaChunkDataArray(byte[] var1, int var2) {
        this.data = var1;
        this.zOffset = var2;
        this.xOffset = var2 + 4;
    }

    public int get(int var1, int var2, int var3) {
        int var4 = var1 << this.xOffset | var3 << this.zOffset | var2;
        int var5 = var4 >> 1;
        int var6 = var4 & 1;
        return var6 == 0 ? this.data[var5] & 15 : this.data[var5] >> 4 & 15;
    }
}

