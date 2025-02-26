package net.minecraft;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public interface class_10846<T> {
    T parse(StringReader stringReader) throws CommandSyntaxException;

    CompletableFuture<Suggestions> listSuggestions(SuggestionsBuilder suggestionsBuilder);

    default <S> class_10846<S> method_68240(final Function<T, S> function) {
        return new class_10846<S>() {
            @Override
            public S parse(StringReader stringReader) throws CommandSyntaxException {
                return function.apply((T)class_10846.this.parse(stringReader));
            }

            @Override
            public CompletableFuture<Suggestions> listSuggestions(SuggestionsBuilder suggestionsBuilder) {
                return class_10846.this.listSuggestions(suggestionsBuilder);
            }
        };
    }

    default <T, O> class_10846<T> method_68239(
        final DynamicOps<O> dynamicOps, final class_10846<O> lvt2, final Codec<T> codec, final DynamicCommandExceptionType dynamicCommandExceptionType
    ) {
        return new class_10846<T>() {
            @Override
            public T parse(StringReader stringReader) throws CommandSyntaxException {
                int i = stringReader.getCursor();
                O object = lvt2.parse(stringReader);
                DataResult<T> dataResult = codec.parse(dynamicOps, object);
                return dataResult.getOrThrow(string -> {
                    stringReader.setCursor(i);
                    return dynamicCommandExceptionType.createWithContext(stringReader, string);
                });
            }

            @Override
            public CompletableFuture<Suggestions> listSuggestions(SuggestionsBuilder suggestionsBuilder) {
                return class_10846.this.listSuggestions(suggestionsBuilder);
            }
        };
    }
}

