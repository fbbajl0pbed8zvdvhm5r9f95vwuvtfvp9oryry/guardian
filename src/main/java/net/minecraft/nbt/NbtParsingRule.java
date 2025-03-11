package net.minecraft.nbt;

import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import javax.annotation.Nullable;
import net.minecraft.util.packrat.ParsingRule;
import net.minecraft.util.packrat.ParsingState;

public class NbtParsingRule<T> implements ParsingRule<StringReader, Dynamic<?>> {
    private final StringNbtReader<T> nbtReader;

    public NbtParsingRule(DynamicOps<T> ops) {
        this.nbtReader = StringNbtReader.fromOps(ops);
    }

    @Nullable
    public Dynamic<T> parse(ParsingState<StringReader> parsingState) {
        parsingState.getReader().skipWhitespace();
        int i = parsingState.getCursor();

        try {
            return new Dynamic<>(this.nbtReader.method_68846(), this.nbtReader.readAsArgument(parsingState.getReader()));
        } catch (Exception exception) {
            parsingState.getErrors().add(i, exception);
            return null;
        }
    }
}

