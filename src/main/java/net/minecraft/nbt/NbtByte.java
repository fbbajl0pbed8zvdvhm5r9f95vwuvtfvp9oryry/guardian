package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public class NbtByte extends NbtElement {
    public byte value;

    public NbtByte(String var1) {
        super(var1);
    }

    public NbtByte(String var1, byte var2) {
        super(var1);
        this.value = var2;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeByte(this.value);
    }

    @Override
    void read(DataInput var1, int var2) {
        this.value = var1.readByte();
    }

    @Override
    public byte getType() {
        return 1;
    }

    @Override
    public String toString() {
        return "" + this.value;
    }

    @Override
    public NbtElement copy() {
        return new NbtByte(this.getName(), this.value);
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
}

