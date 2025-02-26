package net.minecraft;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.command.argument.packrat.ParsingRule;
import net.minecraft.command.argument.packrat.ParsingState;

public class class_10852 implements ParsingRule<StringReader, String> {
    private final int field_57560;
    private final class_10837<CommandSyntaxException> field_57561;

    public class_10852(int i, class_10837<CommandSyntaxException> lvt2) {
        this.field_57560 = i;
        this.field_57561 = lvt2;
    }

    @Nullable
    public String parse(ParsingState<StringReader> parsingState) {
        parsingState.getReader().skipWhitespace();
        int i = parsingState.getCursor();
        String string = parsingState.getReader().readUnquotedString();
        if (string.length() < this.field_57560) {
            parsingState.getErrors().add(i, this.field_57561);
            return null;
        } else {
            return string;
        }
    }
}

