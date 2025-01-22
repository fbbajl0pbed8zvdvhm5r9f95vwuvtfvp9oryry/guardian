package net.minecraft.command.argument.packrat;

import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import net.minecraft.nbt.StringNbtReader;

public class NbtParsingRule<T> implements ParsingRule<StringReader, Dynamic<? extends T>> {
    private final DynamicOps<T> ops;

    public NbtParsingRule(DynamicOps<T> ops) {
        this.ops = ops;
    }

    @Override
    public Optional<Dynamic<? extends T>> parse(ParsingState<StringReader> state) {
        state.getReader().skipWhitespace();
        int i = state.getCursor();

        try {
            return Optional.of(new Dynamic<>(this.ops, StringNbtReader.readAsArgument(this.ops, state.getReader())));
        } catch (Exception exception) {
            state.getErrors().add(i, exception);
            return Optional.empty();
        }
    }
}

