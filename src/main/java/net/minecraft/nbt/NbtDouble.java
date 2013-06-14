package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public class NbtDouble extends NbtElement {
    public double value;

    public NbtDouble(String var1) {
        super(var1);
    }

    public NbtDouble(String var1, double var2) {
        super(var1);
        this.value = var2;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeDouble(this.value);
    }

    @Override
    void read(DataInput var1, int var2) {
        this.value = var1.readDouble();
    }

    @Override
    public byte getType() {
        return 6;
    }

    @Override
    public String toString() {
        return "" + this.value;
    }

    @Override
    public NbtElement copy() {
        return new NbtDouble(this.getName(), this.value);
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
}

