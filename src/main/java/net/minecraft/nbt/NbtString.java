package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public class NbtString extends NbtElement {
    private String value;

    public NbtString() {
        this.value = "";
    }

    public NbtString(String var1) {
        this.value = var1;
        if (var1 == null) {
            throw new IllegalArgumentException("Empty string not allowed");
        }
    }

    @Override
    void write(DataOutput var1) {
        var1.writeUTF(this.value);
    }

    @Override
    void read(DataInput var1, int var2, PositionTracker var3) {
        this.value = var1.readUTF();
        var3.add(16 * this.value.length());
    }

    @Override
    public byte getType() {
        return 8;
    }

    @Override
    public String toString() {
        return "\"" + this.value.replace("\"", "\\\"") + "\"";
    }

    @Override
    public NbtElement copy() {
        return new NbtString(this.value);
    }

    @Override
    public boolean isEmpty() {
        return this.value.isEmpty();
    }

    @Override
    public boolean equals(Object var1) {
        if (!super.equals(var1)) {
            return false;
        }

        NbtString var2 = (NbtString)var1;
        return this.value == null && var2.value == null || this.value != null && this.value.equals(var2.value);
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.value.hashCode();
    }

    @Override
    public String asString() {
        return this.value;
    }
}

