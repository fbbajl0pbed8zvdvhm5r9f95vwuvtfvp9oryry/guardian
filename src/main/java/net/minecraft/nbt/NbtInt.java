package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public class NbtInt extends AbstractNbtNumber {
    private int value;

    NbtInt() {
    }

    public NbtInt(int var1) {
        this.value = var1;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeInt(this.value);
    }

    @Override
    void read(DataInput var1, int var2, PositionTracker var3) {
        var3.add(32L);
        this.value = var1.readInt();
    }

    @Override
    public byte getType() {
        return 3;
    }

    @Override
    public String toString() {
        return "" + this.value;
    }

    @Override
    public NbtElement copy() {
        return new NbtInt(this.value);
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            NbtInt var2 = (NbtInt)var1;
            return this.value == var2.value;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.value;
    }

    @Override
    public long longValue() {
        return this.value;
    }

    @Override
    public int intValue() {
        return this.value;
    }

    @Override
    public short shortValue() {
        return (short)(this.value & 65535);
    }

    @Override
    public byte byteValue() {
        return (byte)(this.value & 0xFF);
    }

    @Override
    public double doubleValue() {
        return this.value;
    }

    @Override
    public float floatValue() {
        return this.value;
    }
}

