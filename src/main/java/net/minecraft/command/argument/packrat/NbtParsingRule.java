package net.minecraft.command.argument.packrat;

import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import javax.annotation.Nullable;
import net.minecraft.nbt.StringNbtReader;

public class NbtParsingRule<T> implements ParsingRule<StringReader, Dynamic<? extends T>> {
    private final DynamicOps<T> ops;
    private final StringNbtReader<T> field_57559;

    public NbtParsingRule(DynamicOps<T> ops) {
        this.ops = ops;
        this.field_57559 = StringNbtReader.method_68662(ops);
    }

    @Nullable
    public Dynamic<? extends T> parse(ParsingState<StringReader> parsingState) {
        parsingState.getReader().skipWhitespace();
        int i = parsingState.getCursor();

        try {
            return new Dynamic<>(this.ops, this.field_57559.readAsArgument(parsingState.getReader()));
        } catch (Exception exception) {
            parsingState.getErrors().add(i, exception);
            return null;
        }
    }
}

