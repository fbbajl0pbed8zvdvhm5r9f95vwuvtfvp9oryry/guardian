package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

public class LongTag extends NumericTag {
    public static final TagType<LongTag> TYPE = new TagType<LongTag>() {
        public LongTag load(DataInput input, int depth, NbtAccounter accounter) throws IOException {
            accounter.accountBits(128L);
            return LongTag.valueOf(input.readLong());
        }

        @Override
        public String getName() {
            return "LONG";
        }

        @Override
        public String getPrettyName() {
            return "TAG_Long";
        }

        @Override
        public boolean isValue() {
            return true;
        }
    };
    private final long data;

    private LongTag(long data) {
        this.data = data;
    }

    public static LongTag valueOf(long data) {
        return data >= -128L && data <= 1024L ? LongTag.Cache.cache[(int)data + 128] : new LongTag(data);
    }

    /**
     * Write the actual data contents of the tag, implemented in NBT extension classes
     */
    @Override
    public void write(DataOutput output) throws IOException {
        output.writeLong(this.data);
    }

    /**
     * Gets the type byte for the tag.
     */
    @Override
    public byte getId() {
        return 4;
    }

    @Override
    public TagType<LongTag> getType() {
        return TYPE;
    }

    @Override
    public String toString() {
        return this.data + "L";
    }

    /**
     * Creates a clone of the tag.
     */
    public LongTag copy() {
        return this;
    }

    @Override
    public boolean equals(Object other) {
        return this == other ? true : other instanceof LongTag && this.data == ((LongTag)other).data;
    }

    @Override
    public int hashCode() {
        return (int)(this.data ^ this.data >>> 32);
    }

    @Override
    public Component getPrettyDisplay(String string, int i) {
        Component component = new TextComponent("L").withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
        return new TextComponent(String.valueOf(this.data)).append(component).withStyle(SYNTAX_HIGHLIGHTING_NUMBER);
    }

    @Override
    public long getAsLong() {
        return this.data;
    }

    @Override
    public int getAsInt() {
        return (int)(this.data & -1L);
    }

    @Override
    public short getAsShort() {
        return (short)(this.data & 65535L);
    }

    @Override
    public byte getAsByte() {
        return (byte)(this.data & 255L);
    }

    @Override
    public double getAsDouble() {
        return this.data;
    }

    @Override
    public float getAsFloat() {
        return (float)this.data;
    }

    @Override
    public Number getAsNumber() {
        return this.data;
    }

    static class Cache {
        static final LongTag[] cache = new LongTag[1153];

        static {
            for (int i = 0; i < cache.length; i++) {
                cache[i] = new LongTag(-128 + i);
            }
        }
    }
}

