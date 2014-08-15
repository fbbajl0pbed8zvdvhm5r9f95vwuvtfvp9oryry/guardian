package net.minecraft.world.chunk;

public class ChunkNibbleStorage {
    private final byte[] data;

    public ChunkNibbleStorage() {
        this.data = new byte[2048];
    }

    public ChunkNibbleStorage(byte[] var1) {
        this.data = var1;
        if (var1.length != 2048) {
            throw new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + var1.length);
        }
    }

    public int get(int var1, int var2, int var3) {
        return this.get(this.getId(var1, var2, var3));
    }

    public void set(int var1, int var2, int var3, int var4) {
        this.set(this.getId(var1, var2, var3), var4);
    }

    private int getId(int var1, int var2, int var3) {
        return var2 << 8 | var3 << 4 | var1;
    }

    public int get(int var1) {
        int var2 = this.getIndex(var1);
        return this.isLower(var1) ? this.data[var2] & 15 : this.data[var2] >> 4 & 15;
    }

    public void set(int var1, int var2) {
        int var3 = this.getIndex(var1);
        if (this.isLower(var1)) {
            this.data[var3] = (byte)(this.data[var3] & 240 | var2 & 15);
        } else {
            this.data[var3] = (byte)(this.data[var3] & 15 | (var2 & 15) << 4);
        }
    }

    private boolean isLower(int var1) {
        return (var1 & 1) == 0;
    }

    private int getIndex(int var1) {
        return var1 >> 1;
    }

    public byte[] getData() {
        return this.data;
    }
}

