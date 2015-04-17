package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;

public class NbtIntArray extends NbtElement {
    private int[] value;

    NbtIntArray() {
    }

    public NbtIntArray(int[] is) {
        this.value = is;
    }

    @Override
    void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeInt(this.value.length);

        for (int i = 0; i < this.value.length; i++) {
            dataOutput.writeInt(this.value[i]);
        }
    }

    @Override
    void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(192L);
        int j = dataInput.readInt();
        nbtReadLimiter.read(32 * j);
        this.value = new int[j];

        for (int k = 0; k < j; k++) {
            this.value[k] = dataInput.readInt();
        }
    }

    @Override
    public byte getType() {
        return 11;
    }

    @Override
    public String toString() {
        String string = "[";

        for (int k : this.value) {
            string = string + k + ",";
        }

        return string + "]";
    }

    @Override
    public NbtElement copy() {
        int[] is = new int[this.value.length];
        System.arraycopy(this.value, 0, is, 0, this.value.length);
        return new NbtIntArray(is);
    }

    @Override
    public boolean equals(Object object) {
        return super.equals(object) ? Arrays.equals(this.value, ((NbtIntArray)object).value) : false;
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ Arrays.hashCode(this.value);
    }

    public int[] getIntArray() {
        return this.value;
    }
}

