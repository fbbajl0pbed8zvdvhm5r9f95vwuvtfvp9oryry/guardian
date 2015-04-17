package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.util.math.MathHelper;

public class NbtDouble extends NbtElement.Number {
    private double value;

    NbtDouble() {
    }

    public NbtDouble(double d) {
        this.value = d;
    }

    @Override
    void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeDouble(this.value);
    }

    @Override
    void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(128L);
        this.value = dataInput.readDouble();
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
    public boolean equals(Object object) {
        if (super.equals(object)) {
            NbtDouble nbtDouble = (NbtDouble)object;
            return this.value == nbtDouble.value;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        long l = Double.doubleToLongBits(this.value);
        return super.hashCode() ^ (int)(l ^ l >>> 32);
    }

    @Override
    public long getLong() {
        return (long)Math.floor(this.value);
    }

    @Override
    public int getInt() {
        return MathHelper.floor(this.value);
    }

    @Override
    public short getShort() {
        return (short)(MathHelper.floor(this.value) & 65535);
    }

    @Override
    public byte getByte() {
        return (byte)(MathHelper.floor(this.value) & 0xFF);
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

