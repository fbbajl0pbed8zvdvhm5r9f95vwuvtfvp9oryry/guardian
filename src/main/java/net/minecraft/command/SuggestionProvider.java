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
        String string2 = string.toLowerCase();

        for (String string3 : iterable) {
            if (string3.toLowerCase().startsWith(string2)) {
                set.add(string3);
            }
        }

        return CompletableFuture.completedFuture(set);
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

