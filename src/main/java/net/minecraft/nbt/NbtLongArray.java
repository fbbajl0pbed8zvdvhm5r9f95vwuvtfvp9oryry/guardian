package net.minecraft.nbt;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.apache.commons.lang3.ArrayUtils;

public class NbtLongArray extends NbtCollection<NbtLong> {
    private long[] value;

    NbtLongArray() {
    }

    public NbtLongArray(long[] ls) {
        this.value = ls;
    }

    public NbtLongArray(LongSet longSet) {
        this.value = longSet.toLongArray();
    }

    public NbtLongArray(List<Long> list) {
        this(buildArray(list));
    }

    private static long[] buildArray(List<Long> list) {
        long[] ls = new long[list.size()];

        for (int i = 0; i < list.size(); i++) {
            Long long_ = list.get(i);
            ls[i] = long_ == null ? 0L : long_;
        }

        return ls;
    }

    @Override
    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeInt(this.value.length);

        for (long l : this.value) {
            dataOutput.writeLong(l);
        }
    }

    @Override
    public void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(192L);
        int j = dataInput.readInt();
        nbtReadLimiter.read(64 * j);
        this.value = new long[j];

        for (int k = 0; k < j; k++) {
            this.value[k] = dataInput.readLong();
        }
    }

    @Override
    public byte getType() {
        return 12;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder("[L;");

        for (int i = 0; i < this.value.length; i++) {
            if (i != 0) {
                stringBuilder.append(',');
            }

            stringBuilder.append(this.value[i]).append('L');
        }

        return stringBuilder.append(']').toString();
    }

    public NbtLongArray copy() {
        long[] ls = new long[this.value.length];
        System.arraycopy(this.value, 0, ls, 0, this.value.length);
        return new NbtLongArray(ls);
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof NbtLongArray && Arrays.equals(this.value, ((NbtLongArray)object).value);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.value);
    }

    @Override
    public Text getDisplayText(String string, int i) {
        LiteralText literalText = new LiteralText("[");
        LiteralText literalText2 = new LiteralText("L");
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

    public long[] getLongArray() {
        return this.value;
    }

    @Override
    public int size() {
        return this.value.length;
    }

    public NbtLong getUnchecked(int i) {
        return new NbtLong(this.value[i]);
    }

    @Override
    public void setUnchecked(int i, NbtElement nbtElement) {
        this.value[i] = ((NbtNumber)nbtElement).getLong();
    }

    @Override
    public void removeUnchecked(int i) {
        this.value = ArrayUtils.remove(this.value, i);
    }
}

