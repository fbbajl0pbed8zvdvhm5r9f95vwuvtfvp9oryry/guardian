package net.minecraft.nbt;

import java.io.DataInput;
import java.io.IOException;

public interface TagType<T extends Tag> {
    T load(DataInput input, int depth, NbtAccounter accounter) throws IOException;

    StreamTagVisitor.ValueResult parse(DataInput input, StreamTagVisitor visitor) throws IOException;

    default void parseRoot(DataInput input, StreamTagVisitor visitor) throws IOException {
        switch (visitor.visitRootEntry(this)) {
            case CONTINUE:
                this.parse(input, visitor);
            case HALT:
            default:
                break;
            case BREAK:
                this.skip(input);
        }
    }

    void skip(DataInput input, int entries) throws IOException;

    void skip(DataInput input) throws IOException;

    default boolean isValue() {
        return false;
    }

    String getName();

    String getPrettyName();

    static TagType<EndTag> createInvalid(final int id) {
        return new TagType<EndTag>() {
            private IOException createException() {
                return new IOException("Invalid tag id: " + id);
            }

            public EndTag load(DataInput dataInput, int i, NbtAccounter nbtAccounter) throws IOException {
                throw this.createException();
            }

            @Override
            public StreamTagVisitor.ValueResult parse(DataInput input, StreamTagVisitor visitor) throws IOException {
                throw this.createException();
            }

            @Override
            public void skip(DataInput input, int entries) throws IOException {
                throw this.createException();
            }

            @Override
            public void skip(DataInput input) throws IOException {
                throw this.createException();
            }

            @Override
            public String getName() {
                return "INVALID[" + id + "]";
            }

            @Override
            public String getPrettyName() {
                return "UNKNOWN_" + id;
            }
        };
    }

    interface StaticSize<T extends Tag> extends TagType<T> {
        @Override
        default void skip(DataInput input) throws IOException {
            input.skipBytes(this.size());
        }

        @Override
        default void skip(DataInput input, int entries) throws IOException {
            input.skipBytes(this.size() * entries);
        }

        int size();
    }

    interface VariableSize<T extends Tag> extends TagType<T> {
        @Override
        default void skip(DataInput input, int entries) throws IOException {
            for (int i = 0; i < entries; i++) {
                this.skip(input);
            }
        }
    }
}

