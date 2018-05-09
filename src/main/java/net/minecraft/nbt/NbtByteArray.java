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
        LiteralText literalText = new LiteralText("[");
        LiteralText literalText2 = new LiteralText("B");
        literalText2.getStyle().setColor(SYNTAX_HIGHLIGHT_NUMBER_TYPE);
        literalText.append(literalText2);
        literalText.append(";");

        for (int j = 0; j < this.value.length; j++) {
            literalText.append(" ");
            LiteralText literalText3 = new LiteralText(String.valueOf(this.value[j]));
            literalText3.getStyle().setColor(SYNTAX_HIGHLIGHT_NUMBER);
            literalText.append(literalText3);
            literalText.append(literalText2);
            if (j != this.value.length - 1) {
                literalText.append(",");
            }
        }

        literalText.append("]");
        return literalText;
    }

    public byte[] getByteArray() {
        return this.value;
    }

    @Override
    public int size() {
        return this.value.length;
    }

    public NbtByte getUnchecked(int i) {
        return new NbtByte(this.value[i]);
    }

    @Override
    public void setUnchecked(int i, NbtElement nbtElement) {
        this.value[i] = ((NbtNumber)nbtElement).getByte();
    }

    @Override
    public void removeUnchecked(int i) {
        this.value = ArrayUtils.remove(this.value, i);
    }
}

