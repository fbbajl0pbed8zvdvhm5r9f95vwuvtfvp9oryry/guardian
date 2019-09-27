package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

public class LongTag extends NumericTag {
    public static final TagType<LongTag> TYPE = new TagType<LongTag>() {
        public LongTag load(DataInput dataInput, int i, NbtAccounter nbtAccounter) throws IOException {
            nbtAccounter.accountBits(128L);
            return LongTag.valueOf(dataInput.readLong());
        }

        public String getName() {
            return "LONG";
        }

        public String getPrettyName() {
            return "TAG_Long";
        }

        public boolean isValue() {
            return true;
        }
    };
    private final long data;

    private LongTag(long l) {
        this.data = l;
    }

    public static LongTag valueOf(long l) {
        return l >= -128L && l <= 1024L ? LongTag.Cache.cache[(int)l + 128] : new LongTag(l);
    }

    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeLong(this.data);
    }

    public byte getId() {
        return 4;
    }

    public TagType<LongTag> getType() {
        return TYPE;
    }

    public String toString() {
        return this.data + "L";
    }

    public LongTag copy() {
        return this;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            return object instanceof LongTag && this.data == ((LongTag)object).data;
        }
    }

    public int hashCode() {
        return (int)(this.data ^ this.data >>> 32);
    }

    public Component getPrettyDisplay(String string, int i) {
        Component component = (new TextComponent("L")).withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
        return (new TextComponent(String.valueOf(this.data))).append(component).withStyle(SYNTAX_HIGHLIGHTING_NUMBER);
    }

    public long getAsLong() {
        return this.data;
    }

    public int getAsInt() {
        return (int)(this.data & -1L);
    }

    public short getAsShort() {
        return (short)((int)(this.data & 65535L));
    }

    public byte getAsByte() {
        return (byte)((int)(this.data & 255L));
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
        static final LongTag[] cache = new LongTag[1153];

        static {
            for(int i = 0; i < cache.length; ++i) {
                cache[i] = new LongTag((long)(-128 + i));
            }

        }
    }
}

