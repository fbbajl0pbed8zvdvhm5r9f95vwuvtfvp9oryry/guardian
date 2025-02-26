package net.minecraft;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.command.argument.packrat.ParsingRule;
import net.minecraft.command.argument.packrat.ParsingState;

public abstract class class_10848 implements ParsingRule<StringReader, String> {
    private final int field_57545;
    private final class_10837<CommandSyntaxException> field_57546;

    public class_10848(int i, class_10837<CommandSyntaxException> lvt2) {
        this.field_57545 = i;
        this.field_57546 = lvt2;
    }

    @Nullable
    public String parse(ParsingState<StringReader> parsingState) {
        StringReader stringReader = parsingState.getReader();
        String string = stringReader.getString();
        int i = stringReader.getCursor();
        int j = i;

        while (j < string.length() && this.method_68243(string.charAt(j))) {
            j++;
        }

        int k = j - i;
        if (k < this.field_57545) {
            parsingState.getErrors().add(parsingState.getCursor(), this.field_57546);
            return null;
        } else {
            stringReader.setCursor(j);
            return string.substring(i, j);
        }
    }

    protected abstract boolean method_68243(char c);
}

