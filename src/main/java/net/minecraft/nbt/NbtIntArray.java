package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.Arrays;

public class NbtIntArray extends NbtElement {
    public int[] value;

    public NbtIntArray(String var1) {
        super(var1);
    }

    public NbtIntArray(String var1, int[] var2) {
        super(var1);
        this.value = var2;
    }

    @Override
    void write(DataOutput var1) {
        var1.writeInt(this.value.length);

        for (int var2 = 0; var2 < this.value.length; var2++) {
            var1.writeInt(this.value[var2]);
        }
    }

    @Override
    void read(DataInput var1, int var2) {
        int var3 = var1.readInt();
        this.value = new int[var3];

        for (int var4 = 0; var4 < var3; var4++) {
            this.value[var4] = var1.readInt();
        }
    }

    @Override
    public byte getType() {
        return 11;
    }

    @Override
    public String toString() {
        String var1 = "[";

        for (int var5 : this.value) {
            var1 = var1 + var5 + ",";
        }

        return var1 + "]";
    }

    @Override
    public NbtElement copy() {
        int[] var1 = new int[this.value.length];
        System.arraycopy(this.value, 0, var1, 0, this.value.length);
        return new NbtIntArray(this.getName(), var1);
    }

    @Override
    public boolean equals(Object var1) {
        if (!super.equals(var1)) {
            return false;
        }

        NbtIntArray var2 = (NbtIntArray)var1;
        return this.value == null && var2.value == null || this.value != null && Arrays.equals(this.value, var2.value);
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ Arrays.hashCode(this.value);
    }
}

