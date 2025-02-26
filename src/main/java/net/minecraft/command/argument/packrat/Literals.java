package net.minecraft.command.argument.packrat;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import it.unimi.dsi.fastutil.chars.CharList;
import java.util.stream.Stream;
import net.minecraft.class_10837;
import net.minecraft.class_9413$class_10851;

public interface Literals {
    static Term<StringReader> string(String string) {
        return new Literals.StringLiteral(string);
    }

    static Term<StringReader> character(final char c) {
        return new class_9413$class_10851(CharList.of(c)) {
            @Override
            protected boolean method_68250(char cx) {
                return c == c;
            }
        };
    }

    static Term<StringReader> method_68248(final char c, final char d) {
        return new class_9413$class_10851(CharList.of(c, d)) {
            @Override
            protected boolean method_68250(char cx) {
                return c == c || c == d;
            }
        };
    }

    static StringReader method_68249(String string, int i) {
        StringReader stringReader = new StringReader(string);
        stringReader.setCursor(i);
        return stringReader;
    }

    final class StringLiteral implements Term<StringReader> {
        private final String field_57556;
        private final class_10837<CommandSyntaxException> field_57557;
        private final Suggestable<StringReader> field_57558;

        public StringLiteral(String string) {
            this.field_57556 = string;
            this.field_57557 = class_10837.method_68201(CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect(), string);
            this.field_57558 = parsingState -> Stream.of(string);
        }

        @Override
        public boolean matches(ParsingState<StringReader> state, ParseResults results, Cut cut) {
            state.getReader().skipWhitespace();
            int i = state.getCursor();
            String string = state.getReader().readUnquotedString();
            if (!string.equals(this.field_57556)) {
                state.getErrors().add(i, this.field_57558, this.field_57557);
                return false;
            } else {
                return true;
            }
        }

        @Override
        public String toString() {
            return "terminal[" + this.field_57556 + "]";
        }
    }
}

