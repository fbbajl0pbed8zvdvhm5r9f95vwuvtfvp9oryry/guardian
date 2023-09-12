package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class EndTag implements Tag {
    private static final int SELF_SIZE_IN_BYTES = 8;
    public static final TagType<EndTag> TYPE = new TagType<EndTag>() {
        public EndTag load(DataInput dataInput, NbtAccounter nbtAccounter) {
            nbtAccounter.accountBytes(8L);
            return EndTag.INSTANCE;
        }

        public StreamTagVisitor.ValueResult parse(DataInput dataInput, StreamTagVisitor streamTagVisitor, NbtAccounter nbtAccounter) {
            nbtAccounter.accountBytes(8L);
            return streamTagVisitor.visitEnd();
        }

        public void skip(DataInput dataInput, int i, NbtAccounter nbtAccounter) {
        }

        public void skip(DataInput dataInput, NbtAccounter nbtAccounter) {
        }

        public String getName() {
            return "END";
        }

        public String getPrettyName() {
            return "TAG_End";
        }

        public boolean isValue() {
            return true;
        }
    };
    public static final EndTag INSTANCE = new EndTag();

    private EndTag() {
    }

    public void write(DataOutput dataOutput) throws IOException {
    }

    public int sizeInBytes() {
        return 8;
    }

    public byte getId() {
        return 0;
    }

    public TagType<EndTag> getType() {
        return TYPE;
    }

    public String toString() {
        return this.getAsString();
    }

    public EndTag copy() {
        return this;
    }

    public void accept(TagVisitor tagVisitor) {
        tagVisitor.visitEnd(this);
    }

    public StreamTagVisitor.ValueResult accept(StreamTagVisitor streamTagVisitor) {
        return streamTagVisitor.visitEnd();
    }
}

