package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public class NbtLong extends NbtElement__Number {
    public long value;

    public NbtLong(String var1) {
        super(var1);
    }

    public NbtLong(String var1, long var2) {
        super(var1);
        this.value = var2;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeLong(this.value);
    }

    @Override
    void read(DataInput var1, int var2) {
        this.value = var1.readLong();
    }

    @Override
    public byte getType() {
        return 4;
    }

    @Override
    public String toString() {
        return "" + this.value + "L";
    }

    @Override
    public NbtElement copy() {
        return new NbtLong(this.getName(), this.value);
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            NbtLong var2 = (NbtLong)var1;
            return this.value == var2.value;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ (int)(this.value ^ this.value >>> 32);
    }

    @Override
    public long getLong() {
        return this.value;
    }

    @Override
    public int getInt() {
        return (int)(this.value & -1L);
    }

    @Override
    public short getShort() {
        return (short)(this.value & 65535L);
    }

    @Override
    public byte getByte() {
        return (byte)(this.value & 255L);
    }

    @Override
    public double getDouble() {
        return this.value;
    }

    @Override
    public float getFloat() {
        return (float)this.value;
    }
}

