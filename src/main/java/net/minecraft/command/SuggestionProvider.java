package net.minecraft.command;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.resource.Identifier;

public interface SuggestionProvider {
    Collection<String> getPlayerNames();

    Collection<String> getTeams();

    Collection<Identifier> getAvailableSounds();

    Collection<Identifier> getAvailableRecipes();

    CompletableFuture<Suggestions> suggest(CommandContext<SuggestionProvider> commandContext, SuggestionsBuilder suggestionsBuilder);

    Collection<String> getCoordinates(boolean bl);

    static CompletableFuture<Suggestions> suggestResource(Iterable<Identifier> iterable, SuggestionsBuilder suggestionsBuilder) {
        return suggestResource(iterable, suggestionsBuilder, "");
    }

    static CompletableFuture<Suggestions> suggestResource(Iterable<Identifier> iterable, SuggestionsBuilder suggestionsBuilder, String string) {
        String string2 = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);
        boolean bl = suggestionsBuilder.getRemaining().indexOf(58) > -1;

        for (Identifier identifier : iterable) {
            if (bl) {
                if (identifier.toString().startsWith(string2)) {
                    suggestionsBuilder.suggest(string + identifier.toString());
                }
            } else if (identifier.getNamespace().startsWith(string2)
                || identifier.getNamespace().equals("minecraft") && identifier.getPath().startsWith(string2)) {
                suggestionsBuilder.suggest(string + identifier.toString());
            }
        }

        return suggestionsBuilder.buildFuture();
    }

    static <T> CompletableFuture<Suggestions> suggestResource(
        Stream<T> stream, SuggestionsBuilder suggestionsBuilder, Function<T, Identifier> function, Function<T, Message> function2, String string
    ) {
        String string2 = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);
        boolean bl = suggestionsBuilder.getRemaining().indexOf(58) > -1;
        stream.forEach(
            object -> {
                Identifier identifier = function.apply((T)object);
                if (bl) {
                    if (identifier.toString().startsWith(string2)) {
                        suggestionsBuilder.suggest(string + identifier.toString(), function2.apply((T)object));
                    }
                } else if (identifier.getNamespace().startsWith(string2)
                    || identifier.getNamespace().equals("minecraft") && identifier.getPath().startsWith(string2)) {
                    suggestionsBuilder.suggest(string + identifier.toString(), function2.apply((T)object));
                }
            }
        );
        return suggestionsBuilder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggestMatching(Iterable<String> iterable, SuggestionsBuilder suggestionsBuilder) {
        String string = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);

        for (String string2 : iterable) {
            if (string2.toLowerCase(Locale.ROOT).startsWith(string)) {
                suggestionsBuilder.suggest(string2);
            }
        }

        return suggestionsBuilder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggestMatching(Stream<String> stream, SuggestionsBuilder suggestionsBuilder) {
        String string = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);
        stream.filter(string2 -> string2.toLowerCase(Locale.ROOT).startsWith(string)).forEach(suggestionsBuilder::suggest);
        return suggestionsBuilder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggestMatching(String[] strings, SuggestionsBuilder suggestionsBuilder) {
        String string = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);

        for (String string2 : strings) {
            if (string2.toLowerCase(Locale.ROOT).startsWith(string)) {
                suggestionsBuilder.suggest(string2);
            }
        }

        return suggestionsBuilder.buildFuture();
    }
}

