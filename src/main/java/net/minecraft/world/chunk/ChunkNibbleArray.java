package net.minecraft.world.chunk;

public class ChunkNibbleArray {
    public final byte[] bytes;
    private final int shiftZ;
    private final int shiftY;

    public ChunkNibbleArray(int var1, int var2) {
        this.bytes = new byte[var1 >> 1];
        this.shiftZ = var2;
        this.shiftY = var2 + 4;
    }

    public ChunkNibbleArray(byte[] var1, int var2) {
        this.bytes = var1;
        this.shiftZ = var2;
        this.shiftY = var2 + 4;
    }

    public int get(int var1, int var2, int var3) {
        int var4 = var2 << this.shiftY | var3 << this.shiftZ | var1;
        int var5 = var4 >> 1;
        int var6 = var4 & 1;
        return var6 == 0 ? this.bytes[var5] & 15 : this.bytes[var5] >> 4 & 15;
    }

    public void set(int var1, int var2, int var3, int var4) {
        int var5 = var2 << this.shiftY | var3 << this.shiftZ | var1;
        int var6 = var5 >> 1;
        int var7 = var5 & 1;
        if (var7 == 0) {
            this.bytes[var6] = (byte)(this.bytes[var6] & 240 | var4 & 15);
        } else {
            this.bytes[var6] = (byte)(this.bytes[var6] & 15 | (var4 & 15) << 4);
        }
    }
}

