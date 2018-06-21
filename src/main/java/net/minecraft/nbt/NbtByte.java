package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class NbtByte extends NbtNumber {
    private byte value;

    NbtByte() {
    }

    public NbtByte(byte b) {
        this.value = b;
    }

    @Override
    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeByte(this.value);
    }

    @Override
    public void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(72L);
        this.value = dataInput.readByte();
    }

    @Override
    public byte getType() {
        return 1;
    }

    @Override
    public String toString() {
        return this.value + "b";
    }

    public NbtByte copy() {
        return new NbtByte(this.value);
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof NbtByte && this.value == ((NbtByte)object).value;
    }

    @Override
    public int hashCode() {
        return this.value;
    }

    @Override
    public Text getDisplayText(String string, int i) {
        Text text = new LiteralText(String.valueOf(this.value));
        text.getStyle().setColor(SYNTAX_HIGHLIGHT_NUMBER);
        Text text2 = new LiteralText("b");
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
        return this.value;
    }

    @Override
    public short getShort() {
        return this.value;
    }

    @Override
    public byte getByte() {
        return this.value;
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

