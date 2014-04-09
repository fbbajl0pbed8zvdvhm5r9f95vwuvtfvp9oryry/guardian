package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.util.math.MathHelper;

public class NbtFloat extends AbstractNbtNumber {
    private float value;

    NbtFloat() {
    }

    public NbtFloat(float var1) {
        this.value = var1;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeFloat(this.value);
    }

    @Override
    void read(DataInput var1, int var2, PositionTracker var3) {
        var3.add(32L);
        this.value = var1.readFloat();
    }

    @Override
    public byte getType() {
        return 5;
    }

    @Override
    public String toString() {
        return "" + this.value + "f";
    }

    @Override
    public NbtElement copy() {
        return new NbtFloat(this.value);
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            NbtFloat var2 = (NbtFloat)var1;
            return this.value == var2.value;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ Float.floatToIntBits(this.value);
    }

    @Override
    public long longValue() {
        return (long)this.value;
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
        return this.value;
    }
}

