package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.apache.commons.lang3.ArrayUtils;

public class NbtIntArray extends NbtCollection<NbtInt> {
    private int[] value;

    NbtIntArray() {
    }

    public NbtIntArray(int[] is) {
        this.value = is;
    }

    public NbtIntArray(List<Integer> list) {
        this(buildArray(list));
    }

    private static int[] buildArray(List<Integer> list) {
        int[] is = new int[list.size()];

        for (int i = 0; i < list.size(); i++) {
            Integer integer = list.get(i);
            is[i] = integer == null ? 0 : integer;
        }

        return is;
    }

    @Override
    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeInt(this.value.length);

        for (int i : this.value) {
            dataOutput.writeInt(i);
        }
    }

    @Override
    public void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(192L);
        int j = dataInput.readInt();
        nbtReadLimiter.read(32 * j);
        this.value = new int[j];

        for (int k = 0; k < j; k++) {
            this.value[k] = dataInput.readInt();
        }
    }

    @Override
    public byte getType() {
        return 11;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder("[I;");

        for (int i = 0; i < this.value.length; i++) {
            if (i != 0) {
                stringBuilder.append(',');
            }

            stringBuilder.append(this.value[i]);
        }

        return stringBuilder.append(']').toString();
    }

    public NbtIntArray copy() {
        int[] is = new int[this.value.length];
        System.arraycopy(this.value, 0, is, 0, this.value.length);
        return new NbtIntArray(is);
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof NbtIntArray && Arrays.equals(this.value, ((NbtIntArray)object).value);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.value);
    }

    public int[] getIntArray() {
        return this.value;
    }

    @Override
    public Text getDisplayText(String string, int i) {
        Text text = new LiteralText("I").setFormatting(SYNTAX_HIGHLIGHT_NUMBER_TYPE);
        Text text2 = new LiteralText("[").append(text).append(";");

        for (int j = 0; j < this.value.length; j++) {
            text2.append(" ").append(new LiteralText(String.valueOf(this.value[j])).setFormatting(SYNTAX_HIGHLIGHT_NUMBER));
            if (j != this.value.length - 1) {
                text2.append(",");
            }
        }

        text2.append("]");
        return text2;
    }

    @Override
    public int size() {
        return this.value.length;
    }

    public NbtInt get(int i) {
        return new NbtInt(this.value[i]);
    }

    public NbtInt set(int i, NbtInt nbtInt) {
        int j = this.value[i];
        this.value[i] = nbtInt.getInt();
        return new NbtInt(j);
    }

    public void add(int i, NbtInt nbtInt) {
        this.value = ArrayUtils.add(this.value, i, nbtInt.getInt());
    }

    @Override
    public boolean setUnchecked(int i, NbtElement nbtElement) {
        if (nbtElement instanceof NbtNumber) {
            this.value[i] = ((NbtNumber)nbtElement).getInt();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean addUnchecked(int i, NbtElement nbtElement) {
        if (nbtElement instanceof NbtNumber) {
            this.value = ArrayUtils.add(this.value, i, ((NbtNumber)nbtElement).getInt());
            return true;
        } else {
            return false;
        }
    }

    public NbtInt remove(int i) {
        int j = this.value[i];
        this.value = ArrayUtils.remove(this.value, i);
        return new NbtInt(j);
    }

    @Override
    public void clear() {
        this.value = new int[0];
    }
}

