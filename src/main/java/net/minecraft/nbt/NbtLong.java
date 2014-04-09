package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public class NbtLong extends AbstractNbtNumber {
    private long value;

    NbtLong() {
    }

    public NbtLong(long var1) {
        this.value = var1;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeLong(this.value);
    }

    @Override
    void read(DataInput var1, int var2, PositionTracker var3) {
        var3.add(64L);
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
        return new NbtLong(this.value);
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
    public long longValue() {
        return this.value;
    }

    @Override
    public int intValue() {
        return (int)(this.value & -1L);
    }

    @Override
    public short shortValue() {
        return (short)(this.value & 65535L);
    }

    @Override
    public byte byteValue() {
        return (byte)(this.value & 255L);
    }

    @Override
    public double doubleValue() {
        return this.value;
    }

    @Override
    public float floatValue() {
        return (float)this.value;
    }
}

