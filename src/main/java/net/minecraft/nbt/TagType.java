package net.minecraft.nbt;

import java.io.DataInput;
import java.io.IOException;

public interface TagType<T extends Tag> {
    T load(DataInput var1, int var2, NbtAccounter var3) throws IOException;

    default boolean isValue() {
        return false;
    }

    String getName();

    String getPrettyName();

    static TagType<EndTag> createInvalid(final int i) {
        return new TagType<EndTag>() {
            public EndTag load(DataInput dataInput, int ix, NbtAccounter nbtAccounter) throws IOException {
                throw new IllegalArgumentException("Invalid tag id: " + i);
            }

            public String getName() {
                return "INVALID[" + i + "]";
            }

            public String getPrettyName() {
                return "UNKNOWN_" + i;
            }
        };
    }
}

