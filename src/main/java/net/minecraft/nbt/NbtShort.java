package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public class NbtShort extends AbstractNbtNumber {
    private short value;

    public NbtShort() {
    }

    public NbtShort(short var1) {
        this.value = var1;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeShort(this.value);
    }

    @Override
    void read(DataInput var1, int var2, PositionTracker var3) {
        var3.add(16L);
        this.value = var1.readShort();
    }

    @Override
    public byte getType() {
        return 2;
    }

    @Override
    public String toString() {
        return "" + this.value + "s";
    }

    @Override
    public NbtElement copy() {
        return new NbtShort(this.value);
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            NbtShort var2 = (NbtShort)var1;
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

