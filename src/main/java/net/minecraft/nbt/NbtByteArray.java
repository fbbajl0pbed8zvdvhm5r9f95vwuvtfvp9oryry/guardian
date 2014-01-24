package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.Arrays;

public class NbtByteArray extends NbtElement {
    private byte[] value;

    NbtByteArray() {
    }

    public NbtByteArray(byte[] var1) {
        this.value = var1;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeInt(this.value.length);
        var1.write(this.value);
    }

    @Override
    void read(DataInput var1, int var2, NbtReadLimiter var3) {
        int var4 = var1.readInt();
        var3.read(8 * var4);
        this.value = new byte[var4];
        var1.readFully(this.value);
    }

    @Override
    public byte getType() {
        return 7;
    }

    @Override
    public String toString() {
        return "[" + this.value.length + " bytes]";
    }

    @Override
    public NbtElement copy() {
        byte[] var1 = new byte[this.value.length];
        System.arraycopy(this.value, 0, var1, 0, this.value.length);
        return new NbtByteArray(var1);
    }

    @Override
    public boolean equals(Object var1) {
        return super.equals(var1) ? Arrays.equals(this.value, ((NbtByteArray)var1).value) : false;
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ Arrays.hashCode(this.value);
    }

    public byte[] getByteArray() {
        return this.value;
    }
}

