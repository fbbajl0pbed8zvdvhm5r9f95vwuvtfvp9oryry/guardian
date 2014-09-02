package net.minecraft.world.chunk;

public class ChunkNibbleArray {
    private final byte[] bytes;

    public ChunkNibbleArray() {
        this.bytes = new byte[2048];
    }

    public ChunkNibbleArray(byte[] var1) {
        this.bytes = var1;
        if (var1.length != 2048) {
            throw new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + var1.length);
        }
    }

    public int get(int var1, int var2, int var3) {
        return this.get(this.getIndex(var1, var2, var3));
    }

    public void set(int var1, int var2, int var3, int var4) {
        this.set(this.getIndex(var1, var2, var3), var4);
    }

    private int getIndex(int var1, int var2, int var3) {
        return var2 << 8 | var3 << 4 | var1;
    }

    public int get(int var1) {
        int var2 = this.getMetaIndex(var1);
        return this.isLowerMetaIndex(var1) ? this.bytes[var2] & 15 : this.bytes[var2] >> 4 & 15;
    }

    public void set(int var1, int var2) {
        int var3 = this.getMetaIndex(var1);
        if (this.isLowerMetaIndex(var1)) {
            this.bytes[var3] = (byte)(this.bytes[var3] & 240 | var2 & 15);
        } else {
            this.bytes[var3] = (byte)(this.bytes[var3] & 15 | (var2 & 15) << 4);
        }
    }

    private boolean isLowerMetaIndex(int var1) {
        return (var1 & 1) == 0;
    }

    private int getMetaIndex(int var1) {
        return var1 >> 1;
    }

    public byte[] getValue() {
        return this.bytes;
    }
}

