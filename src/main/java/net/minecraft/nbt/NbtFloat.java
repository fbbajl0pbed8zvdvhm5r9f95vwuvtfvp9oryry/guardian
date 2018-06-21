package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class NbtFloat extends NbtNumber {
    private float value;

    NbtFloat() {
    }

    public NbtFloat(float f) {
        this.value = f;
    }

    @Override
    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeFloat(this.value);
    }

    @Override
    public void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(96L);
        this.value = dataInput.readFloat();
    }

    @Override
    public byte getType() {
        return 5;
    }

    @Override
    public String toString() {
        return this.value + "f";
    }

    public NbtFloat copy() {
        return new NbtFloat(this.value);
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof NbtFloat && this.value == ((NbtFloat)object).value;
    }

    @Override
    public int hashCode() {
        return Float.floatToIntBits(this.value);
    }

    @Override
    public Text getDisplayText(String string, int i) {
        Text text = new LiteralText(String.valueOf(this.value));
        text.getStyle().setColor(SYNTAX_HIGHLIGHT_NUMBER);
        Text text2 = new LiteralText("f");
        text2.getStyle().setColor(SYNTAX_HIGHLIGHT_NUMBER_TYPE);
        text.append(text2);
        return text;
    }

    @Override
    public long getLong() {
        return (long)this.value;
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
        return this.value;
    }

    @Override
    public Number getNumber() {
        return this.value;
    }
}

