package net.minecraft.command;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public interface SuggestionProvider {
    Collection<String> getPlayerNames();

    Collection<String> getTeams();

    static CompletableFuture<Collection<String>> suggestMatching(Iterable<String> iterable, String string) {
        Set<String> set = Sets.newHashSet();

        for (String string2 : iterable) {
            if (string2.startsWith(string)) {
                set.add(string2);
            }
        }

        return CompletableFuture.completedFuture(set);
    }

    static CompletableFuture<Collection<String>> suggestMatching(String[] strings, String string) {
        Set<String> set = Sets.newHashSet();

        for (String string2 : strings) {
            if (string2.startsWith(string)) {
                set.add(string2);
            }
        }

        return CompletableFuture.completedFuture(set);
    }
}

