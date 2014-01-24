package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.Arrays;

public class NbtIntArray extends NbtElement {
    private int[] value;

    NbtIntArray() {
    }

    public NbtIntArray(int[] var1) {
        this.value = var1;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeInt(this.value.length);

        for (int var2 = 0; var2 < this.value.length; var2++) {
            var1.writeInt(this.value[var2]);
        }
    }

    @Override
    void read(DataInput var1, int var2, NbtReadLimiter var3) {
        int var4 = var1.readInt();
        var3.read(32 * var4);
        this.value = new int[var4];

        for (int var5 = 0; var5 < var4; var5++) {
            this.value[var5] = var1.readInt();
        }
    }

    @Override
    public byte getType() {
        return 11;
    }

    @Override
    public String toString() {
        String var1 = "[";

        for (int var5 : this.value) {
            var1 = var1 + var5 + ",";
        }

        return var1 + "]";
    }

    @Override
    public NbtElement copy() {
        int[] var1 = new int[this.value.length];
        System.arraycopy(this.value, 0, var1, 0, this.value.length);
        return new NbtIntArray(var1);
    }

    @Override
    public boolean equals(Object var1) {
        return super.equals(var1) ? Arrays.equals(this.value, ((NbtIntArray)var1).value) : false;
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ Arrays.hashCode(this.value);
    }

    public int[] getIntArray() {
        return this.value;
    }
}

