package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class NbtDouble extends NbtNumber {
    private double value;

    NbtDouble() {
    }

    public NbtDouble(double d) {
        this.value = d;
    }

    @Override
    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeDouble(this.value);
    }

    @Override
    public void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(128L);
        this.value = dataInput.readDouble();
    }

    @Override
    public byte getType() {
        return 6;
    }

    @Override
    public String toString() {
        return this.value + "d";
    }

    public NbtDouble copy() {
        return new NbtDouble(this.value);
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof NbtDouble && this.value == ((NbtDouble)object).value;
    }

    @Override
    public int hashCode() {
        long l = Double.doubleToLongBits(this.value);
        return (int)(l ^ l >>> 32);
    }

    @Override
    public Text getDisplayText(String string, int i) {
        Text text = new LiteralText(String.valueOf(this.value));
        text.getStyle().setColor(SYNTAX_HIGHLIGHT_NUMBER);
        Text text2 = new LiteralText("d");
        text2.getStyle().setColor(SYNTAX_HIGHLIGHT_NUMBER_TYPE);
        text.append(text2);
        return text;
    }

    @Override
    public long getLong() {
        return (long)Math.floor(this.value);
    }

    @Override
    public int getInt() {
        return MathHelper.floor(this.value);
    }

    @Override
    public short getShort() {
        return (short)(MathHelper.floor(this.value) & 65535);
    }

    @Override
    public byte getByte() {
        return (byte)(MathHelper.floor(this.value) & 0xFF);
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

