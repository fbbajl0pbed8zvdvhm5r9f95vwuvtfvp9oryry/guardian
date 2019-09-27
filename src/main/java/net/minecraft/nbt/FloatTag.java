package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.Mth;

public class FloatTag extends NumericTag {
    public static final FloatTag ZERO = new FloatTag(0.0F);
    public static final TagType<FloatTag> TYPE = new TagType<FloatTag>() {
        public FloatTag load(DataInput dataInput, int i, NbtAccounter nbtAccounter) throws IOException {
            nbtAccounter.accountBits(96L);
            return FloatTag.valueOf(dataInput.readFloat());
        }

        public String getName() {
            return "FLOAT";
        }

        public String getPrettyName() {
            return "TAG_Float";
        }

        public boolean isValue() {
            return true;
        }
    };
    private final float data;

    private FloatTag(float f) {
        this.data = f;
    }

    public static FloatTag valueOf(float f) {
        return f == 0.0F ? ZERO : new FloatTag(f);
    }

    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeFloat(this.data);
    }

    public byte getId() {
        return 5;
    }

    public TagType<FloatTag> getType() {
        return TYPE;
    }

    public String toString() {
        return this.data + "f";
    }

    public FloatTag copy() {
        return this;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            return object instanceof FloatTag && this.data == ((FloatTag)object).data;
        }
    }

    public int hashCode() {
        return Float.floatToIntBits(this.data);
    }

    public Component getPrettyDisplay(String string, int i) {
        Component component = (new TextComponent("f")).withStyle(SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
        return (new TextComponent(String.valueOf(this.data))).append(component).withStyle(SYNTAX_HIGHLIGHTING_NUMBER);
    }

    public long getAsLong() {
        return (long)this.data;
    }

    public int getAsInt() {
        return Mth.floor(this.data);
    }

    public short getAsShort() {
        return (short)(Mth.floor(this.data) & '\uffff');
    }

    public byte getAsByte() {
        return (byte)(Mth.floor(this.data) & 255);
    }

    public double getAsDouble() {
        return (double)this.data;
    }

    public float getAsFloat() {
        return this.data;
    }

    public Number getAsNumber() {
        return this.data;
    }
}

