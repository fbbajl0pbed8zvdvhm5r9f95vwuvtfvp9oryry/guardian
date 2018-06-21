package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class NbtInt extends NbtNumber {
    private int value;

    NbtInt() {
    }

    public NbtInt(int i) {
        this.value = i;
    }

    @Override
    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeInt(this.value);
    }

    @Override
    public void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(96L);
        this.value = dataInput.readInt();
    }

    @Override
    public byte getType() {
        return 3;
    }

    @Override
    public String toString() {
        return String.valueOf(this.value);
    }

    public NbtInt copy() {
        return new NbtInt(this.value);
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof NbtInt && this.value == ((NbtInt)object).value;
    }

    @Override
    public int hashCode() {
        return this.value;
    }

    @Override
    public Text getDisplayText(String string, int i) {
        Text text = new LiteralText(String.valueOf(this.value));
        text.getStyle().setColor(SYNTAX_HIGHLIGHT_NUMBER);
        return text;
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

    @Override
    public Number getNumber() {
        return this.value;
    }
}

