package net.minecraft.server.network;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface TextFilter {
    TextFilter DUMMY = new TextFilter() {
        public void join() {
        }

        public void leave() {
        }

        public CompletableFuture<FilteredText<String>> processStreamMessage(String string) {
            return CompletableFuture.completedFuture(FilteredText.passThrough(string));
        }

        public CompletableFuture<List<FilteredText<String>>> processMessageBundle(List<String> list) {
            return CompletableFuture.completedFuture((List)list.stream().map(FilteredText::passThrough).collect(ImmutableList.toImmutableList()));
        }
    };

    void join();

    void leave();

    CompletableFuture<FilteredText<String>> processStreamMessage(String var1);

    CompletableFuture<List<FilteredText<String>>> processMessageBundle(List<String> var1);
}

