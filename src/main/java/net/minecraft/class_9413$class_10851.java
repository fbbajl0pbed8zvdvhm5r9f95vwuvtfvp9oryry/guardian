package net.minecraft;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import it.unimi.dsi.fastutil.chars.CharList;
import java.util.stream.Collectors;
import net.minecraft.command.argument.packrat.Cut;
import net.minecraft.command.argument.packrat.ParseResults;
import net.minecraft.command.argument.packrat.ParsingState;
import net.minecraft.command.argument.packrat.Suggestable;
import net.minecraft.command.argument.packrat.Term;

public abstract class class_9413$class_10851 implements Term<StringReader> {
    private final class_10837<CommandSyntaxException> field_57554;
    private final Suggestable<StringReader> field_57555;

    public class_9413$class_10851(CharList charList) {
        String string = charList.intStream().mapToObj(Character::toString).collect(Collectors.joining("|"));
        this.field_57554 = class_10837.method_68201(CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect(), String.valueOf(string));
        this.field_57555 = parsingState -> charList.intStream().mapToObj(Character::toString);
    }

    @Override
    public boolean matches(ParsingState<StringReader> state, ParseResults results, Cut cut) {
        state.getReader().skipWhitespace();
        int i = state.getCursor();
        if (state.getReader().canRead() && this.method_68250(state.getReader().read())) {
            return true;
        }

        state.getErrors().add(i, this.field_57555, this.field_57554);
        return false;
    }

    protected abstract boolean method_68250(char c);
}

