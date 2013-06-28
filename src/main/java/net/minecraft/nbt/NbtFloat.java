package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public class NbtFloat extends NbtElement {
    public float value;

    public NbtFloat(String var1) {
        super(var1);
    }

    public NbtFloat(String var1, float var2) {
        super(var1);
        this.value = var2;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeFloat(this.value);
    }

    @Override
    void read(DataInput var1, int var2) {
        this.value = var1.readFloat();
    }

    @Override
    public byte getType() {
        return 5;
    }

    @Override
    public String toString() {
        return "" + this.value;
    }

    @Override
    public NbtElement copy() {
        return new NbtFloat(this.getName(), this.value);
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
}

