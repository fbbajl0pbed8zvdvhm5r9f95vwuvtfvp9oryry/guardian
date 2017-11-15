package net.minecraft.command;

import com.google.common.collect.Sets;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.resource.Identifier;

public interface SuggestionProvider {
    Collection<String> getPlayerNames();

    Collection<String> getTeams();

    Collection<Identifier> getAvailableSounds();

    CompletableFuture<Collection<String>> suggest(CommandContext<SuggestionProvider> commandContext, String string);

    static CompletableFuture<Collection<String>> suggestResource(Iterable<Identifier> iterable, String string) {
        Set<String> set = Sets.newHashSet();
        String string2 = string.toLowerCase();

        for (Identifier identifier : iterable) {
            if (identifier.toString().startsWith(string2)) {
                set.add(identifier.toString());
            }
        }

        return CompletableFuture.completedFuture(set);
    }

    static CompletableFuture<Collection<String>> suggestMatching(Iterable<String> iterable, String string) {
        Set<String> set = Sets.newHashSet();
        String string2 = string.toLowerCase();

        for (String string3 : iterable) {
            if (string3.toLowerCase().startsWith(string2)) {
                set.add(string3);
            }
        }

        return CompletableFuture.completedFuture(set);
    }

    static CompletableFuture<Collection<String>> suggestMatching(Stream<String> stream, String string) {
        String string2 = string.toLowerCase();
        return CompletableFuture.completedFuture(stream.filter(string2x -> string2x.startsWith(string2)).collect(Collectors.toList()));
    }

    static CompletableFuture<Collection<String>> suggestMatching(String[] strings, String string) {
        Set<String> set = Sets.newHashSet();
        String string2 = string.toLowerCase();

        for (String string3 : strings) {
            if (string3.toLowerCase().startsWith(string2)) {
                set.add(string3);
            }
        }

        return CompletableFuture.completedFuture(set);
    }
}

