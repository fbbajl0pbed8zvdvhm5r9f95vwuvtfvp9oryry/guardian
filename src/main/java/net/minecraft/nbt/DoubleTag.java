package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.util.Mth;

public class DoubleTag extends NumericTag {
    private static final int SELF_SIZE_IN_BYTES = 16;
    public static final DoubleTag ZERO = new DoubleTag(0.0);
    public static final TagType<DoubleTag> TYPE = new TagType.StaticSize<DoubleTag>() {
        public DoubleTag load(DataInput dataInput, NbtAccounter nbtAccounter) throws IOException {
            return DoubleTag.valueOf(readAccounted(dataInput, nbtAccounter));
        }

        public StreamTagVisitor.ValueResult parse(DataInput dataInput, StreamTagVisitor streamTagVisitor, NbtAccounter nbtAccounter) throws IOException {
            return streamTagVisitor.visit(readAccounted(dataInput, nbtAccounter));
        }

        private static double readAccounted(DataInput dataInput, NbtAccounter nbtAccounter) throws IOException {
            nbtAccounter.accountBytes(16L);
            return dataInput.readDouble();
        }

        public int size() {
            return 8;
        }

        public String getName() {
            return "DOUBLE";
        }

        public String getPrettyName() {
            return "TAG_Double";
        }

        public boolean isValue() {
            return true;
        }
    };
    private final double data;

    private DoubleTag(double d) {
        this.data = d;
    }

    public static DoubleTag valueOf(double d) {
        return d == 0.0 ? ZERO : new DoubleTag(d);
    }

    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeDouble(this.data);
    }

    public int sizeInBytes() {
        return 16;
    }

    public byte getId() {
        return 6;
    }

    public TagType<DoubleTag> getType() {
        return TYPE;
    }

    public DoubleTag copy() {
        return this;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            return object instanceof DoubleTag && this.data == ((DoubleTag)object).data;
        }
    }

    public int hashCode() {
        long l = Double.doubleToLongBits(this.data);
        return (int)(l ^ l >>> 32);
    }

    public void accept(TagVisitor tagVisitor) {
        tagVisitor.visitDouble(this);
    }

    public long getAsLong() {
        return (long)Math.floor(this.data);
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
        return this.data;
    }

    public float getAsFloat() {
        return (float)this.data;
    }

    public Number getAsNumber() {
        return this.data;
    }

    public StreamTagVisitor.ValueResult accept(StreamTagVisitor streamTagVisitor) {
        return streamTagVisitor.visit(this.data);
    }
}

