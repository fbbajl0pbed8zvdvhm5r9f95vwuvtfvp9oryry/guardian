package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class NbtLong extends NbtNumber {
    private long value;

    NbtLong() {
    }

    public NbtLong(long l) {
        this.value = l;
    }

    @Override
    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeLong(this.value);
    }

    @Override
    public void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(128L);
        this.value = dataInput.readLong();
    }

    @Override
    public byte getType() {
        return 4;
    }

    @Override
    public String toString() {
        return this.value + "L";
    }

    public NbtLong copy() {
        return new NbtLong(this.value);
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof NbtLong && this.value == ((NbtLong)object).value;
    }

    @Override
    public int hashCode() {
        return (int)(this.value ^ this.value >>> 32);
    }

    @Override
    public Text getDisplayText(String string, int i) {
        Text text = new LiteralText(String.valueOf(this.value));
        text.getStyle().setColor(SYNTAX_HIGHLIGHT_NUMBER);
        Text text2 = new LiteralText("L");
        text2.getStyle().setColor(SYNTAX_HIGHLIGHT_NUMBER_TYPE);
        text.append(text2);
        return text;
    }

    @Override
    public long getLong() {
        return this.value;
    }

    @Override
    public int getInt() {
        return (int)(this.value & -1L);
    }

    @Override
    public short getShort() {
        return (short)(this.value & 65535L);
    }

    @Override
    public byte getByte() {
        return (byte)(this.value & 255L);
    }

    @Override
    public double getDouble() {
        return this.value;
    }

    @Override
    public float getFloat() {
        return (float)this.value;
    }

    @Override
    public Number getNumber() {
        return this.value;
    }
}

