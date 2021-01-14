package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

public class IntTag extends NumericTag {
    public static final TagType<IntTag> TYPE = new TagType<IntTag>() {
        public IntTag load(DataInput input, int depth, NbtAccounter accounter) throws IOException {
            accounter.accountBits(96L);
            return IntTag.valueOf(input.readInt());
        }

        @Override
        public String getName() {
            return "INT";
        }

        @Override
        public String getPrettyName() {
            return "TAG_Int";
        }

        @Override
        public boolean isValue() {
            return true;
        }
    };
    private final int data;

    private IntTag(int data) {
        this.data = data;
    }

    public static IntTag valueOf(int data) {
        return data >= -128 && data <= 1024 ? IntTag.Cache.cache[data + 128] : new IntTag(data);
    }

    /**
     * Write the actual data contents of the tag, implemented in NBT extension classes
     */
    @Override
    public void write(DataOutput output) throws IOException {
        output.writeInt(this.data);
    }

    /**
     * Gets the type byte for the tag.
     */
    @Override
    public byte getId() {
        return 3;
    }

    @Override
    public TagType<IntTag> getType() {
        return TYPE;
    }

    @Override
    public String toString() {
        return String.valueOf(this.data);
    }

    /**
     * Creates a clone of the tag.
     */
    public IntTag copy() {
        return this;
    }

    @Override
    public boolean equals(Object other) {
        return this == other ? true : other instanceof IntTag && this.data == ((IntTag)other).data;
    }

    @Override
    public int hashCode() {
        return this.data;
    }

    @Override
    public Component getPrettyDisplay(String string, int i) {
        return new TextComponent(String.valueOf(this.data)).withStyle(SYNTAX_HIGHLIGHTING_NUMBER);
    }

    @Override
    public long getAsLong() {
        return this.data;
    }

    @Override
    public int getAsInt() {
        return this.data;
    }

    @Override
    public short getAsShort() {
        return (short)(this.data & 65535);
    }

    @Override
    public byte getAsByte() {
        return (byte)(this.data & 0xFF);
    }

    @Override
    public double getAsDouble() {
        return this.data;
    }

    @Override
    public float getAsFloat() {
        return this.data;
    }

    @Override
    public Number getAsNumber() {
        return this.data;
    }

    static class Cache {
        static final IntTag[] cache = new IntTag[1153];

        static {
            for (int i = 0; i < cache.length; i++) {
                cache[i] = new IntTag(-128 + i);
            }
        }
    }
}

