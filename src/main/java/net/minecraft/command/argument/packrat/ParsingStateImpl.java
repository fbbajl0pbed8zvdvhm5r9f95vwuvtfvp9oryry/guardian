package net.minecraft.command.argument.packrat;

import com.mojang.brigadier.StringReader;
import net.minecraft.class_10832;

public class ParsingStateImpl extends class_10832<StringReader> {
    private final StringReader reader;

    public ParsingStateImpl(ParseErrorList<StringReader> parseErrorList, StringReader stringReader) {
        super(parseErrorList);
        this.reader = stringReader;
    }

    public StringReader getReader() {
        return this.reader;
    }

    @Override
    public int getCursor() {
        return this.reader.getCursor();
    }

    @Override
    public void setCursor(int cursor) {
        this.reader.setCursor(cursor);
    }
}

