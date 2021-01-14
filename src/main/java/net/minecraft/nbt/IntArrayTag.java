package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import org.apache.commons.lang3.ArrayUtils;

public class IntArrayTag extends CollectionTag<IntTag> {
    public static final TagType<IntArrayTag> TYPE = new TagType<IntArrayTag>() {
        public IntArrayTag load(DataInput input, int depth, NbtAccounter accounter) throws IOException {
            accounter.accountBits(192L);
            int i = input.readInt();
            accounter.accountBits(32L * i);
            int[] is = new int[i];

            for (int j = 0; j < i; j++) {
                is[j] = input.readInt();
            }

            return new IntArrayTag(is);
        }

        @Override
        public String getName() {
            return "INT[]";
        }

        @Override
        public String getPrettyName() {
            return "TAG_Int_Array";
        }
    };
    private int[] data;

    public IntArrayTag(int[] data) {
        this.data = data;
    }

    public IntArrayTag(List<Integer> dataList) {
        this(toArray(dataList));
    }

    private static int[] toArray(List<Integer> dataList) {
        int[] is = new int[dataList.size()];

        for (int i = 0; i < dataList.size(); i++) {
            Integer integer = dataList.get(i);
            is[i] = integer == null ? 0 : integer;
        }

        return is;
    }

    /**
     * Write the actual data contents of the tag, implemented in NBT extension classes
     */
    @Override
    public void write(DataOutput output) throws IOException {
        output.writeInt(this.data.length);

        for (int i : this.data) {
            output.writeInt(i);
        }
    }

    /**
     * Gets the type byte for the tag.
     */
    @Override
    public byte getId() {
        return 11;
    }

    @Override
    public TagType<IntArrayTag> getType() {
        return TYPE;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder("[I;");

        for (int i = 0; i < this.data.length; i++) {
            if (i != 0) {
                stringBuilder.append(',');
            }

            stringBuilder.append(this.data[i]);
        }

        return stringBuilder.append(']').toString();
    }

    /**
     * Creates a clone of the tag.
     */
    public IntArrayTag copy() {
        int[] is = new int[this.data.length];
        System.arraycopy(this.data, 0, is, 0, this.data.length);
        return new IntArrayTag(is);
    }

    @Override
    public boolean equals(Object other) {
        return this == other ? true : other instanceof IntArrayTag && Arrays.equals(this.data, ((IntArrayTag)other).data);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.data);
    }

    public int[] getAsIntArray() {
        return this.data;
    }

    @Override
    public Component getPrettyDisplay(String string, int i) {
        Component component = new TextComponent("I").withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
        MutableComponent mutableComponent = new TextComponent("[").append(component).append(";");

        for (int j = 0; j < this.data.length; j++) {
            mutableComponent.append(" ").append(new TextComponent(String.valueOf(this.data[j])).withStyle(SYNTAX_HIGHLIGHTING_NUMBER));
            if (j != this.data.length - 1) {
                mutableComponent.append(",");
            }
        }

        mutableComponent.append("]");
        return mutableComponent;
    }

    @Override
    public int size() {
        return this.data.length;
    }

    public IntTag get(int i) {
        return IntTag.valueOf(this.data[i]);
    }

    public IntTag set(int i, IntTag intTag) {
        int j = this.data[i];
        this.data[i] = intTag.getAsInt();
        return IntTag.valueOf(j);
    }

    public void add(int i, IntTag intTag) {
        this.data = ArrayUtils.add(this.data, i, intTag.getAsInt());
    }

    @Override
    public boolean setTag(int index, Tag nbt) {
        if (nbt instanceof NumericTag) {
            this.data[index] = ((NumericTag)nbt).getAsInt();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean addTag(int index, Tag nbt) {
        if (nbt instanceof NumericTag) {
            this.data = ArrayUtils.add(this.data, index, ((NumericTag)nbt).getAsInt());
            return true;
        } else {
            return false;
        }
    }

    public IntTag remove(int i) {
        int j = this.data[i];
        this.data = ArrayUtils.remove(this.data, i);
        return IntTag.valueOf(j);
    }

    @Override
    public byte getElementType() {
        return 3;
    }

    @Override
    public void clear() {
        this.data = new int[0];
    }
}

