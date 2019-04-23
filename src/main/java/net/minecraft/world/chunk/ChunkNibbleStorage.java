package net.minecraft.world.chunk;

import javax.annotation.Nullable;

public class ChunkNibbleStorage {
    @Nullable
    protected byte[] data;

    public ChunkNibbleStorage() {
    }

    public ChunkNibbleStorage(byte[] bs) {
        this.data = bs;
        if (bs.length != 2048) {
            throw new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + bs.length);
        }
    }

    protected ChunkNibbleStorage(int i) {
        this.data = new byte[i];
    }

    public int get(int i, int j, int k) {
        return this.get(this.getId(i, j, k));
    }

    public void set(int i, int j, int k, int l) {
        this.set(this.getId(i, j, k), l);
    }

    protected int getId(int i, int j, int k) {
        return j << 8 | k << 4 | i;
    }

    private int get(int i) {
        if (this.data == null) {
            return 0;
        }

        int j = this.getIndex(i);
        return this.isLower(i) ? this.data[j] & 15 : this.data[j] >> 4 & 15;
    }

    private void set(int i, int j) {
        if (this.data == null) {
            this.data = new byte[2048];
        }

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
        if (this.data == null) {
            this.data = new byte[2048];
        }

        return this.data;
    }

    public ChunkNibbleStorage m_47388603() {
        return this.data == null ? new ChunkNibbleStorage() : new ChunkNibbleStorage((byte[])this.data.clone());
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < 4096; i++) {
            stringBuilder.append(Integer.toHexString(this.get(i)));
            if ((i & 15) == 15) {
                stringBuilder.append("\n");
            }

            if ((i & 0xFF) == 255) {
                stringBuilder.append("\n");
            }
        }

        return stringBuilder.toString();
    }

    public boolean m_89775998() {
        return this.data == null;
    }
}

