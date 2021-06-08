package net.minecraft.world.level.chunk;

import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.VisibleForDebug;

public class DataLayer {
    public static final int SIZE = 2048;
    public static final int LAYER_SIZE = 128;
    private static final int NIBBLE_SIZE = 4;
    @Nullable
    protected byte[] data;

    public DataLayer() {
    }

    public DataLayer(byte[] data) {
        this.data = data;
        if (data.length != 2048) {
            throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + data.length));
        }
    }

    protected DataLayer(int size) {
        this.data = new byte[size];
    }

    /**
     * Returns the nibble of data corresponding to the passed in x, y, z. y is at most 6 bits, z is at most 4.
     */
    public int get(int x, int y, int z) {
        return this.get(this.getIndex(x, y, z));
    }

    /**
     * Arguments are x, y, z, val. Sets the nibble of data at x << 11 | z << 7 | y to val.
     */
    public void set(int x, int y, int z, int value) {
        this.set(this.getIndex(x, y, z), value);
    }

    protected int getIndex(int x, int y, int z) {
        return y << 8 | z << 4 | x;
    }

    private int get(int index) {
        if (this.data == null) {
            return 0;
        }

        int i = this.getPosition(index);
        return this.isFirst(index) ? this.data[i] & 15 : this.data[i] >> 4 & 15;
    }

    private void set(int index, int value) {
        if (this.data == null) {
            this.data = new byte[2048];
        }

        int i = this.getPosition(index);
        if (this.isFirst(index)) {
            this.data[i] = (byte)(this.data[i] & 240 | value & 15);
        } else {
            this.data[i] = (byte)(this.data[i] & 15 | (value & 15) << 4);
        }
    }

    private boolean isFirst(int index) {
        return (index & 1) == 0;
    }

    private int getPosition(int index) {
        return index >> 1;
    }

    public byte[] getData() {
        if (this.data == null) {
            this.data = new byte[2048];
        }

        return this.data;
    }

    public DataLayer copy() {
        return this.data == null ? new DataLayer() : new DataLayer((byte[])this.data.clone());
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

    @VisibleForDebug
    public String layerToString(int i) {
        StringBuilder stringBuilder = new StringBuilder();

        for (int j = 0; j < 256; j++) {
            stringBuilder.append(Integer.toHexString(this.get(j)));
            if ((j & 15) == 15) {
                stringBuilder.append("\n");
            }
        }

        return stringBuilder.toString();
    }

    public boolean isEmpty() {
        return this.data == null;
    }
}

