package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.util.math.MathHelper;

public class NbtDouble extends AbstractNbtNumber {
    private double value;

    NbtDouble() {
    }

    public NbtDouble(double var1) {
        this.value = var1;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeDouble(this.value);
    }

    @Override
    void read(DataInput var1, int var2, PositionTracker var3) {
        var3.add(64L);
        this.value = var1.readDouble();
    }

    @Override
    public byte getType() {
        return 6;
    }

    @Override
    public String toString() {
        return "" + this.value + "d";
    }

    @Override
    public NbtElement copy() {
        return new NbtDouble(this.value);
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            NbtDouble var2 = (NbtDouble)var1;
            return this.value == var2.value;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        long var1 = Double.doubleToLongBits(this.value);
        return super.hashCode() ^ (int)(var1 ^ var1 >>> 32);
    }

    @Override
    public long longValue() {
        return (long)Math.floor(this.value);
    }

    @Override
    public int intValue() {
        return MathHelper.floor(this.value);
    }

    @Override
    public short shortValue() {
        return (short)(MathHelper.floor(this.value) & 65535);
    }

    @Override
    public byte byteValue() {
        return (byte)(MathHelper.floor(this.value) & 0xFF);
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

