package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public class NbtByte extends AbstractNbtNumber {
    private byte value;

    NbtByte() {
    }

    public NbtByte(byte var1) {
        this.value = var1;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeByte(this.value);
    }

    @Override
    void read(DataInput var1, int var2, PositionTracker var3) {
        var3.add(8L);
        this.value = var1.readByte();
    }

    @Override
    public byte getType() {
        return 1;
    }

    @Override
    public String toString() {
        return "" + this.value + "b";
    }

    @Override
    public NbtElement copy() {
        return new NbtByte(this.value);
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            NbtByte var2 = (NbtByte)var1;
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
        return this.value;
    }

    @Override
    public byte byteValue() {
        return this.value;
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

