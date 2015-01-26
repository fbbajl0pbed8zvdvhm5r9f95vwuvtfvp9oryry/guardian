package net.minecraft.world.chunk;

public class ChunkNibbleStorage {
    private final byte[] data;

    public ChunkNibbleStorage() {
        this.data = new byte[2048];
    }

    public ChunkNibbleStorage(byte[] bs) {
        this.data = bs;
        if (bs.length != 2048) {
            throw new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + bs.length);
        }
    }

    public int get(int i, int j, int k) {
        return this.get(this.getId(i, j, k));
    }

    public void set(int i, int j, int k, int l) {
        this.set(this.getId(i, j, k), l);
    }

    private int getId(int i, int j, int k) {
        return j << 8 | k << 4 | i;
    }

    public int get(int i) {
        int j = this.getIndex(i);
        return this.isLower(i) ? this.data[j] & 15 : this.data[j] >> 4 & 15;
    }

    public void set(int i, int j) {
        int k = this.getIndex(i);
        if (this.isLower(i)) {
            this.data[k] = (byte)(this.data[k] & 240 | j & 15);
        } else {
            this.data[k] = (byte)(this.data[k] & 15 | (j & 15) << 4);
        }
    }

    private boolean isLower(int i) {
        return (i & 1) == 0;
    }

    private int getIndex(int i) {
        return i >> 1;
    }

    public byte[] getData() {
        return this.data;
    }
}

