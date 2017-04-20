package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class NbtByteArray extends NbtElement {
    private byte[] value;

    NbtByteArray() {
    }

    public NbtByteArray(byte[] bs) {
        this.value = bs;
    }

    public NbtByteArray(List<Byte> list) {
        this(buildArray(list));
    }

    private static byte[] buildArray(List<Byte> list) {
        byte[] bs = new byte[list.size()];

        for (int i = 0; i < list.size(); i++) {
            Byte byte_ = list.get(i);
            bs[i] = byte_ == null ? 0 : byte_;
        }

        return bs;
    }

    @Override
    void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeInt(this.value.length);
        dataOutput.write(this.value);
    }

    @Override
    void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(192L);
        int j = dataInput.readInt();
        nbtReadLimiter.read(8 * j);
        this.value = new byte[j];
        dataInput.readFully(this.value);
    }

    @Override
    public byte getType() {
        return 7;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder("[B;");

        for (int i = 0; i < this.value.length; i++) {
            if (i != 0) {
                stringBuilder.append(',');
            }

            stringBuilder.append(this.value[i]).append('B');
        }

        return stringBuilder.append(']').toString();
    }

    @Override
    public NbtElement copy() {
        byte[] bs = new byte[this.value.length];
        System.arraycopy(this.value, 0, bs, 0, this.value.length);
        return new NbtByteArray(bs);
    }

    @Override
    public boolean equals(Object object) {
        return super.equals(object) && Arrays.equals(this.value, ((NbtByteArray)object).value);
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ Arrays.hashCode(this.value);
    }

    public byte[] getByteArray() {
        return this.value;
    }
}

