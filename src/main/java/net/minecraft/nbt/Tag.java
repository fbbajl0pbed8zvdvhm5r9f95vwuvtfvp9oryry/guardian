package net.minecraft.nbt;

import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public interface Tag {
    ChatFormatting SYNTAX_HIGHLIGHTING_KEY = ChatFormatting.AQUA;
    ChatFormatting SYNTAX_HIGHLIGHTING_STRING = ChatFormatting.GREEN;
    ChatFormatting SYNTAX_HIGHLIGHTING_NUMBER = ChatFormatting.GOLD;
    ChatFormatting SYNTAX_HIGHLIGHTING_NUMBER_TYPE = ChatFormatting.RED;

    /**
     * Write the actual data contents of the tag, implemented in NBT extension classes
     */
    void write(DataOutput output) throws IOException;

    @Override
    String toString();

    /**
     * Gets the type byte for the tag.
     */
    byte getId();

    TagType<?> getType();

    /**
     * Creates a deep copy of the value held by this tag. Primitive and string tage will return the same tag instance while all other objects will return a new tag instance with the copied data.
     */
    Tag copy();

    default String getAsString() {
        return this.toString();
    }

    default Component getPrettyDisplay() {
        return this.getPrettyDisplay("", 0);
    }

    Component getPrettyDisplay(String string, int i);
}

