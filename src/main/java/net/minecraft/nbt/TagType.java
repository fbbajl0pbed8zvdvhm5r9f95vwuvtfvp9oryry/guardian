package net.minecraft.nbt;

import java.io.DataInput;
import java.io.IOException;

public interface TagType<T extends Tag> {
    T load(DataInput input, int depth, NbtAccounter accounter) throws IOException;

    default boolean isValue() {
        return false;
    }

    String getName();

    String getPrettyName();

    static TagType<EndTag> createInvalid(final int id) {
        return new TagType<EndTag>() {
            public EndTag load(DataInput input, int depth, NbtAccounter accounter) throws IOException {
                throw new IllegalArgumentException("Invalid tag id: " + id);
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
}

