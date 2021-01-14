package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

public class EndTag implements Tag {
    public static final TagType<EndTag> TYPE = new TagType<EndTag>() {
        public EndTag load(DataInput input, int depth, NbtAccounter accounter) {
            accounter.accountBits(64L);
            return EndTag.INSTANCE;
        }

        @Override
        public String getName() {
            return "END";
        }

        @Override
        public String getPrettyName() {
            return "TAG_End";
        }

        @Override
        public boolean isValue() {
            return true;
        }
    };
    public static final EndTag INSTANCE = new EndTag();

    private EndTag() {
    }

    /**
     * Write the actual data contents of the tag, implemented in NBT extension classes
     */
    @Override
    public void write(DataOutput output) throws IOException {
    }

    /**
     * Gets the type byte for the tag.
     */
    @Override
    public byte getId() {
        return 0;
    }

    @Override
    public TagType<EndTag> getType() {
        return TYPE;
    }

    @Override
    public String toString() {
        return "END";
    }

    /**
     * Creates a clone of the tag.
     */
    public EndTag copy() {
        return this;
    }

    @Override
    public Component getPrettyDisplay(String string, int i) {
        return TextComponent.EMPTY;
    }
}

