package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Rule;

public class TagParseRule<T> implements Rule<StringReader, Dynamic<? extends T>> {
    private final DynamicOps<T> ops;

    public TagParseRule(DynamicOps<T> dynamicOps) {
        this.ops = dynamicOps;
    }

    @Override
    public Optional<Dynamic<? extends T>> parse(ParseState<StringReader> parseState) {
        parseState.input().skipWhitespace();
        int i = parseState.mark();

        try {
            return Optional.of(new Dynamic<>(this.ops, TagParser.parseAsArgument(this.ops, parseState.input())));
        } catch (Exception exception) {
            parseState.errorCollector().store(i, exception);
            return Optional.empty();
        }
    }
}

