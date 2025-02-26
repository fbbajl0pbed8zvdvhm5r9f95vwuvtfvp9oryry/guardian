package net.minecraft.command.argument.packrat;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.util.Identifier;

public class AnyIdParsingRule implements ParsingRule<StringReader, Identifier> {
    public static final ParsingRule<StringReader, Identifier> INSTANCE = new AnyIdParsingRule();

    private AnyIdParsingRule() {
    }

    @Nullable
    public Identifier parse(ParsingState<StringReader> parsingState) {
        parsingState.getReader().skipWhitespace();

        try {
            return Identifier.fromCommandInputNonEmpty(parsingState.getReader());
        } catch (CommandSyntaxException commandSyntaxException) {
            return null;
        }
    }
}

