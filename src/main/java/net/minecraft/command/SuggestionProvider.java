package net.minecraft.command;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resource.Identifier;

public interface SuggestionProvider {
    Collection<String> getPlayerNames();

    default Collection<String> getSelectedEntities() {
        return Collections.emptyList();
    }

    Collection<String> getTeams();

    Collection<Identifier> getAvailableSounds();

    Collection<Identifier> getAvailableRecipes();

    CompletableFuture<Suggestions> suggest(CommandContext<SuggestionProvider> commandContext, SuggestionsBuilder suggestionsBuilder);

    Collection<SuggestionProvider.Coordinate> getCoordinates(boolean bl);

    boolean hasPermissions(int i);

    static <T> void filterResources(Iterable<T> iterable, String string, Function<T, Identifier> function, Consumer<T> consumer) {
        boolean bl = string.indexOf(58) > -1;

        for (T object : iterable) {
            Identifier identifier = function.apply(object);
            if (bl) {
                String string2 = identifier.toString();
                if (string2.startsWith(string)) {
                    consumer.accept(object);
                }
            } else if (identifier.getNamespace().startsWith(string) || identifier.getNamespace().equals("minecraft") && identifier.getPath().startsWith(string)
                )
             {
                consumer.accept(object);
            }
        }
    }

    static <T> void filterResources(Iterable<T> iterable, String string, String string2, Function<T, Identifier> function, Consumer<T> consumer) {
        if (string.isEmpty()) {
            iterable.forEach(consumer);
        } else {
            String string3 = Strings.commonPrefix(string, string2);
            if (!string3.isEmpty()) {
                String string4 = string.substring(string3.length());
                filterResources(iterable, string4, function, consumer);
            }
        }
    }

    static CompletableFuture<Suggestions> suggestResource(Iterable<Identifier> iterable, SuggestionsBuilder suggestionsBuilder, String string) {
        String string2 = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);
        filterResources(iterable, string2, string, identifier -> identifier, identifier -> suggestionsBuilder.suggest(string + identifier));
        return suggestionsBuilder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggestResource(Iterable<Identifier> iterable, SuggestionsBuilder suggestionsBuilder) {
        String string = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);
        filterResources(iterable, string, identifier -> identifier, identifier -> suggestionsBuilder.suggest(identifier.toString()));
        return suggestionsBuilder.buildFuture();
    }

    static <T> CompletableFuture<Suggestions> suggestResource(
        Iterable<T> iterable, SuggestionsBuilder suggestionsBuilder, Function<T, Identifier> function, Function<T, Message> function2
    ) {
        String string = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);
        filterResources(iterable, string, function, object -> suggestionsBuilder.suggest(function.apply(object).toString(), function2.apply(object)));
        return suggestionsBuilder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggestResource(Stream<Identifier> stream, SuggestionsBuilder suggestionsBuilder) {
        return suggestResource(stream::iterator, suggestionsBuilder);
    }

    static <T> CompletableFuture<Suggestions> suggestResource(
        Stream<T> stream, SuggestionsBuilder suggestionsBuilder, Function<T, Identifier> function, Function<T, Message> function2
    ) {
        return suggestResource(stream::iterator, suggestionsBuilder, function, function2);
    }

    static CompletableFuture<Suggestions> suggestCoordinates(
        String string, Collection<SuggestionProvider.Coordinate> collection, SuggestionsBuilder suggestionsBuilder, Predicate<String> predicate
    ) {
        List<String> list = Lists.newArrayList();
        boolean bl = true;
        if (Strings.isNullOrEmpty(string)) {
            for (SuggestionProvider.Coordinate coordinate : collection) {
                list.add(coordinate.x);
            }

            for (SuggestionProvider.Coordinate coordinate2 : collection) {
                list.add(coordinate2.x + " " + coordinate2.y);
            }

            for (SuggestionProvider.Coordinate coordinate3 : collection) {
                String string2 = coordinate3.x + " " + coordinate3.y + " " + coordinate3.z;
                if (!predicate.test(string2)) {
                    bl = false;
                    break;
                }

                list.add(string2);
            }
        } else {
            String[] strings = string.split(" ");
            if (strings.length == 1) {
                for (SuggestionProvider.Coordinate coordinate4 : collection) {
                    list.add(strings[0] + " " + coordinate4.y);
                }

                for (SuggestionProvider.Coordinate coordinate5 : collection) {
                    String string3 = strings[0] + " " + coordinate5.y + " " + coordinate5.z;
                    if (!predicate.test(string3)) {
                        bl = false;
                        break;
                    }

                    list.add(string3);
                }
            } else if (strings.length == 2) {
                for (SuggestionProvider.Coordinate coordinate6 : collection) {
                    String string4 = strings[0] + " " + strings[1] + " " + coordinate6.z;
                    if (!predicate.test(string4)) {
                        bl = false;
                        break;
                    }

                    list.add(string4);
                }
            }
        }

        return bl ? suggestMatching(list, suggestionsBuilder) : suggestionsBuilder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggestHorizontalCoordinates(
        String string, Collection<SuggestionProvider.Coordinate> collection, SuggestionsBuilder suggestionsBuilder
    ) {
        List<String> list = Lists.newArrayList();
        if (Strings.isNullOrEmpty(string)) {
            for (SuggestionProvider.Coordinate coordinate : collection) {
                list.add(coordinate.x);
            }

            for (SuggestionProvider.Coordinate coordinate2 : collection) {
                list.add(coordinate2.x + " " + coordinate2.y);
            }
        } else {
            String[] strings = string.split(" ");
            if (strings.length == 1) {
                for (SuggestionProvider.Coordinate coordinate3 : collection) {
                    list.add(strings[0] + " " + coordinate3.z);
                }
            }
        }

        return suggestMatching(list, suggestionsBuilder);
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

    class Coordinate {
        public static final SuggestionProvider.Coordinate DEFAULT_LOCAL = new SuggestionProvider.Coordinate("^", "^", "^");
        public static final SuggestionProvider.Coordinate DEFAULT_GLOBAL = new SuggestionProvider.Coordinate("~", "~", "~");
        public final String x;
        public final String y;
        public final String z;

        public Coordinate(String string, String string2, String string3) {
            this.x = string;
            this.y = string2;
            this.z = string3;
        }
    }
}

