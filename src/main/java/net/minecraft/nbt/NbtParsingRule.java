package net.minecraft.nbt;

import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import javax.annotation.Nullable;
import net.minecraft.util.packrat.ParsingRule;
import net.minecraft.util.packrat.ParsingState;

public class NbtParsingRule<T> implements ParsingRule<StringReader, Dynamic<? extends T>> {
    private final DynamicOps<T> ops;
    private final StringNbtReader<T> nbtReader;

    public NbtParsingRule(DynamicOps<T> ops) {
        this.ops = ops;
        this.nbtReader = StringNbtReader.fromOps(ops);
    }

    @Nullable
    public Dynamic<? extends T> parse(ParsingState<StringReader> parsingState) {
        parsingState.getReader().skipWhitespace();
        int i = parsingState.getCursor();

        try {
            return new Dynamic<>(this.ops, this.nbtReader.readAsArgument(parsingState.getReader()));
        } catch (Exception exception) {
            parsingState.getErrors().add(i, exception);
            return null;
        }
    }
}

