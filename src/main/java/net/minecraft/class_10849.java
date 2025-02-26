package net.minecraft;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.command.argument.packrat.ParsingRule;
import net.minecraft.command.argument.packrat.ParsingState;

public abstract class class_10849 implements ParsingRule<StringReader, String> {
    private final class_10837<CommandSyntaxException> field_57547;
    private final class_10837<CommandSyntaxException> field_57548;

    public class_10849(class_10837<CommandSyntaxException> lvt1, class_10837<CommandSyntaxException> lvt2) {
        this.field_57547 = lvt1;
        this.field_57548 = lvt2;
    }

    @Nullable
    public String parse(ParsingState<StringReader> parsingState) {
        StringReader stringReader = parsingState.getReader();
        stringReader.skipWhitespace();
        String string = stringReader.getString();
        int i = stringReader.getCursor();
        int j = i;

        while (j < string.length() && this.method_68245(string.charAt(j))) {
            j++;
        }

        int k = j - i;
        if (k == 0) {
            parsingState.getErrors().add(parsingState.getCursor(), this.field_57547);
            return null;
        } else if (string.charAt(i) != '_' && string.charAt(j - 1) != '_') {
            stringReader.setCursor(j);
            return string.substring(i, j);
        } else {
            parsingState.getErrors().add(parsingState.getCursor(), this.field_57548);
            return null;
        }
    }

    protected abstract boolean method_68245(char c);
}

