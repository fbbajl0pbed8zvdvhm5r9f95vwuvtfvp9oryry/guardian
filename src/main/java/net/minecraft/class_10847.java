package net.minecraft;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.command.argument.packrat.ParsingRule;
import net.minecraft.command.argument.packrat.ParsingState;

public final class class_10847 implements ParsingRule<StringReader, String> {
    private final Pattern field_57543;
    private final class_10837<CommandSyntaxException> field_57544;

    public class_10847(Pattern pattern, class_10837<CommandSyntaxException> lvt2) {
        this.field_57543 = pattern;
        this.field_57544 = lvt2;
    }

    public String parse(ParsingState<StringReader> parsingState) {
        StringReader stringReader = parsingState.getReader();
        String string = stringReader.getString();
        Matcher matcher = this.field_57543.matcher(string).region(stringReader.getCursor(), string.length());
        if (!matcher.lookingAt()) {
            parsingState.getErrors().add(parsingState.getCursor(), this.field_57544);
            return null;
        } else {
            stringReader.setCursor(matcher.end());
            return matcher.group(0);
        }
    }
}

