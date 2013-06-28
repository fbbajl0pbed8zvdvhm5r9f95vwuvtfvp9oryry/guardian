package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public class NbtShort extends NbtElement {
    public short value;

    public NbtShort(String var1) {
        super(var1);
    }

    public NbtShort(String var1, short var2) {
        super(var1);
        this.value = var2;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeShort(this.value);
    }

    @Override
    void read(DataInput var1, int var2) {
        this.value = var1.readShort();
    }

    @Override
    public byte getType() {
        return 2;
    }

    @Override
    public String toString() {
        return "" + this.value;
    }

    @Override
    public NbtElement copy() {
        return new NbtShort(this.getName(), this.value);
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
}

