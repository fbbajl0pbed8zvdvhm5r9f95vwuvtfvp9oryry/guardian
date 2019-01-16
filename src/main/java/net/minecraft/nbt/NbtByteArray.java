package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.apache.commons.lang3.ArrayUtils;

public class NbtByteArray extends NbtCollection<NbtByte> {
    private byte[] value;

    NbtByteArray() {
    }

    public NbtByteArray(byte[] bs) {
        this.value = bs;
    }

    public NbtByteArray(List<Byte> list) {
        this(buildArray(list));
    }

    private static byte[] buildArray(List<Byte> list) {
        byte[] bs = new byte[list.size()];

        for (int i = 0; i < list.size(); i++) {
            Byte byte_ = list.get(i);
            bs[i] = byte_ == null ? 0 : byte_;
        }

        return bs;
    }

    @Override
    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeInt(this.value.length);
        dataOutput.write(this.value);
    }

    @Override
    public void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(192L);
        int j = dataInput.readInt();
        nbtReadLimiter.read(8 * j);
        this.value = new byte[j];
        dataInput.readFully(this.value);
    }

    @Override
    public byte getType() {
        return 7;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder("[B;");

        for (int i = 0; i < this.value.length; i++) {
            if (i != 0) {
                stringBuilder.append(',');
            }

            stringBuilder.append(this.value[i]).append('B');
        }

        return stringBuilder.append(']').toString();
    }

    @Override
    public NbtElement copy() {
        byte[] bs = new byte[this.value.length];
        System.arraycopy(this.value, 0, bs, 0, this.value.length);
        return new NbtByteArray(bs);
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof NbtByteArray && Arrays.equals(this.value, ((NbtByteArray)object).value);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.value);
    }

    @Override
    public Text getDisplayText(String string, int i) {
        Text text = new LiteralText("B").setFormatting(SYNTAX_HIGHLIGHT_NUMBER_TYPE);
        Text text2 = new LiteralText("[").append(text).append(";");

        for (int j = 0; j < this.value.length; j++) {
            Text text3 = new LiteralText(String.valueOf(this.value[j])).setFormatting(SYNTAX_HIGHLIGHT_NUMBER);
            text2.append(" ").append(text3).append(text);
            if (j != this.value.length - 1) {
                text2.append(",");
            }
        }

        text2.append("]");
        return text2;
    }

    public byte[] getByteArray() {
        return this.value;
    }

    @Override
    public int size() {
        return this.value.length;
    }

    public NbtByte get(int i) {
        return new NbtByte(this.value[i]);
    }

    public NbtByte set(int i, NbtByte nbtByte) {
        byte b = this.value[i];
        this.value[i] = nbtByte.getByte();
        return new NbtByte(b);
    }

    public void add(int i, NbtByte nbtByte) {
        this.value = ArrayUtils.add(this.value, i, nbtByte.getByte());
    }

    @Override
    public boolean setUnchecked(int i, NbtElement nbtElement) {
        if (nbtElement instanceof NbtNumber) {
            this.value[i] = ((NbtNumber)nbtElement).getByte();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean addUnchecked(int i, NbtElement nbtElement) {
        if (nbtElement instanceof NbtNumber) {
            this.value = ArrayUtils.add(this.value, i, ((NbtNumber)nbtElement).getByte());
            return true;
        } else {
            return false;
        }
    }

    public NbtByte remove(int i) {
        byte b = this.value[i];
        this.value = ArrayUtils.remove(this.value, i);
        return new NbtByte(b);
    }

    @Override
    public void clear() {
        this.value = new byte[0];
    }
}

