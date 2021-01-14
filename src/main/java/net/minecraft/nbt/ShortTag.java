package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

public class ShortTag extends NumericTag {
    public static final TagType<ShortTag> TYPE = new TagType<ShortTag>() {
        public ShortTag load(DataInput input, int depth, NbtAccounter accounter) throws IOException {
            accounter.accountBits(80L);
            return ShortTag.valueOf(input.readShort());
        }

        @Override
        public String getName() {
            return "SHORT";
        }

        @Override
        public String getPrettyName() {
            return "TAG_Short";
        }

        @Override
        public boolean isValue() {
            return true;
        }
    };
    private final short data;

    private ShortTag(short data) {
        this.data = data;
    }

    public static ShortTag valueOf(short data) {
        return data >= -128 && data <= 1024 ? ShortTag.Cache.cache[data + 128] : new ShortTag(data);
    }

    /**
     * Write the actual data contents of the tag, implemented in NBT extension classes
     */
    @Override
    public void write(DataOutput output) throws IOException {
        output.writeShort(this.data);
    }

    /**
     * Gets the type byte for the tag.
     */
    @Override
    public byte getId() {
        return 2;
    }

    @Override
    public TagType<ShortTag> getType() {
        return TYPE;
    }

    @Override
    public String toString() {
        return this.data + "s";
    }

    /**
     * Creates a clone of the tag.
     */
    public ShortTag copy() {
        return this;
    }

    @Override
    public boolean equals(Object other) {
        return this == other ? true : other instanceof ShortTag && this.data == ((ShortTag)other).data;
    }

    @Override
    public int hashCode() {
        return this.data;
    }

    @Override
    public Component getPrettyDisplay(String string, int i) {
        Component component = new TextComponent("s").withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
        return new TextComponent(String.valueOf(this.data)).append(component).withStyle(SYNTAX_HIGHLIGHTING_NUMBER);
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
        return this.data;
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
        static final ShortTag[] cache = new ShortTag[1153];

        static {
            for (int i = 0; i < cache.length; i++) {
                cache[i] = new ShortTag((short)(-128 + i));
            }
        }
    }
}

