package net.minecraft;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;

public abstract class class_10850<T> implements ArgumentType<T> {
    private final class_10846<T> field_57549;

    public class_10850(class_10846<T> lvt1) {
        this.field_57549 = lvt1;
    }

    @Override
    public T parse(StringReader stringReader) throws CommandSyntaxException {
        return this.field_57549.parse(stringReader);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return this.field_57549.listSuggestions(suggestionsBuilder);
    }
}

