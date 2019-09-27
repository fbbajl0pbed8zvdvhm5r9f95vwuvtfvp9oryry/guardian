package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

public class ShortTag extends NumericTag {
    public static final TagType<ShortTag> TYPE = new TagType<ShortTag>() {
        public ShortTag load(DataInput dataInput, int i, NbtAccounter nbtAccounter) throws IOException {
            nbtAccounter.accountBits(80L);
            return ShortTag.valueOf(dataInput.readShort());
        }

        public String getName() {
            return "SHORT";
        }

        public String getPrettyName() {
            return "TAG_Short";
        }

        public boolean isValue() {
            return true;
        }
    };
    private final short data;

    private ShortTag(short s) {
        this.data = s;
    }

    public static ShortTag valueOf(short s) {
        return s >= -128 && s <= 1024 ? ShortTag.Cache.cache[s + 128] : new ShortTag(s);
    }

    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeShort(this.data);
    }

    public byte getId() {
        return 2;
    }

    public TagType<ShortTag> getType() {
        return TYPE;
    }

    public String toString() {
        return this.data + "s";
    }

    public ShortTag copy() {
        return this;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            return object instanceof ShortTag && this.data == ((ShortTag)object).data;
        }
    }

    public int hashCode() {
        return this.data;
    }

    public Component getPrettyDisplay(String string, int i) {
        Component component = (new TextComponent("s")).withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
        return (new TextComponent(String.valueOf(this.data))).append(component).withStyle(SYNTAX_HIGHLIGHTING_NUMBER);
    }

    public long getAsLong() {
        return (long)this.data;
    }

    public int getAsInt() {
        return this.data;
    }

    public short getAsShort() {
        return this.data;
    }

    public byte getAsByte() {
        return (byte)(this.data & 255);
    }

    public double getAsDouble() {
        return (double)this.data;
    }

    public float getAsFloat() {
        return (float)this.data;
    }

    public Number getAsNumber() {
        return this.data;
    }

    static class Cache {
        static final ShortTag[] cache = new ShortTag[1153];

        static {
            for(int i = 0; i < cache.length; ++i) {
                cache[i] = new ShortTag((short)(-128 + i));
            }

        }
    }
}

