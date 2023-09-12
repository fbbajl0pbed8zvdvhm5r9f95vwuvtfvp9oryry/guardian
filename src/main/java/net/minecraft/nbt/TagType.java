package net.minecraft.nbt;

import java.io.DataInput;
import java.io.IOException;

public interface TagType<T extends Tag> {
    T load(DataInput var1, NbtAccounter var2) throws IOException;

    StreamTagVisitor.ValueResult parse(DataInput var1, StreamTagVisitor var2, NbtAccounter var3) throws IOException;

    default void parseRoot(DataInput dataInput, StreamTagVisitor streamTagVisitor, NbtAccounter nbtAccounter) throws IOException {
        switch (streamTagVisitor.visitRootEntry(this)) {
            case CONTINUE:
                this.parse(dataInput, streamTagVisitor, nbtAccounter);
            case HALT:
            default:
                break;
            case BREAK:
                this.skip(dataInput, nbtAccounter);
        }

    }

    void skip(DataInput var1, int var2, NbtAccounter var3) throws IOException;

    void skip(DataInput var1, NbtAccounter var2) throws IOException;

    default boolean isValue() {
        return false;
    }

    String getName();

    String getPrettyName();

    static TagType<EndTag> createInvalid(final int i) {
        return new TagType<EndTag>() {
            private IOException createException() {
                return new IOException("Invalid tag id: " + i);
            }

            public EndTag load(DataInput dataInput, NbtAccounter nbtAccounter) throws IOException {
                throw this.createException();
            }

            public StreamTagVisitor.ValueResult parse(DataInput dataInput, StreamTagVisitor streamTagVisitor, NbtAccounter nbtAccounter) throws IOException {
                throw this.createException();
            }

            public void skip(DataInput dataInput, int ix, NbtAccounter nbtAccounter) throws IOException {
                throw this.createException();
            }

            public void skip(DataInput dataInput, NbtAccounter nbtAccounter) throws IOException {
                throw this.createException();
            }

            public String getName() {
                return "INVALID[" + i + "]";
            }

            public String getPrettyName() {
                return "UNKNOWN_" + i;
            }
        };
    }

    public interface VariableSize<T extends Tag> extends TagType<T> {
        default void skip(DataInput dataInput, int i, NbtAccounter nbtAccounter) throws IOException {
            for(int j = 0; j < i; ++j) {
                this.skip(dataInput, nbtAccounter);
            }

        }
    }

    public interface StaticSize<T extends Tag> extends TagType<T> {
        default void skip(DataInput dataInput, NbtAccounter nbtAccounter) throws IOException {
            dataInput.skipBytes(this.size());
        }

        default void skip(DataInput dataInput, int i, NbtAccounter nbtAccounter) throws IOException {
            dataInput.skipBytes(this.size() * i);
        }

        int size();
    }
}

