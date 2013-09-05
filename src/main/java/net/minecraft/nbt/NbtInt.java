package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public class NbtInt extends NbtElement__Number {
    public int value;

    public NbtInt(String var1) {
        super(var1);
    }

    public NbtInt(String var1, int var2) {
        super(var1);
        this.value = var2;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeInt(this.value);
    }

    @Override
    void read(DataInput var1, int var2) {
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
        return new NbtInt(this.getName(), this.value);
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
    public long getLong() {
        return this.value;
    }

    @Override
    public int getInt() {
        return this.value;
    }

    @Override
    public short getShort() {
        return (short)(this.value & 65535);
    }

    @Override
    public byte getByte() {
        return (byte)(this.value & 0xFF);
    }

    @Override
    public double getDouble() {
        return this.value;
    }

    @Override
    public float getFloat() {
        return this.value;
    }
}

