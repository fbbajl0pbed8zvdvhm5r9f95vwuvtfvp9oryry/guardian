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
        Text text = new LiteralText("L").setFormatting(SYNTAX_HIGHLIGHT_NUMBER_TYPE);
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

    public long[] getLongArray() {
        return this.value;
    }

    @Override
    public int size() {
        return this.value.length;
    }

    public NbtLong get(int i) {
        return new NbtLong(this.value[i]);
    }

    public NbtLong set(int i, NbtLong nbtLong) {
        long l = this.value[i];
        this.value[i] = nbtLong.getLong();
        return new NbtLong(l);
    }

    public void add(int i, NbtLong nbtLong) {
        this.value = ArrayUtils.add(this.value, i, nbtLong.getLong());
    }

    @Override
    public boolean setUnchecked(int i, NbtElement nbtElement) {
        if (nbtElement instanceof NbtNumber) {
            this.value[i] = ((NbtNumber)nbtElement).getLong();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean addUnchecked(int i, NbtElement nbtElement) {
        if (nbtElement instanceof NbtNumber) {
            this.value = ArrayUtils.add(this.value, i, ((NbtNumber)nbtElement).getLong());
            return true;
        } else {
            return false;
        }
    }

    public NbtLong remove(int i) {
        long l = this.value[i];
        this.value = ArrayUtils.remove(this.value, i);
        return new NbtLong(l);
    }

    @Override
    public void clear() {
        this.value = new long[0];
    }
}

