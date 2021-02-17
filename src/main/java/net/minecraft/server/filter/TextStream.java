package net.minecraft.server.filter;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_5513$class_5837;

public interface TextStream {
    TextStream field_28862 = new TextStream() {
        @Override
        public void onConnect() {
        }

        @Override
        public void onDisconnect() {
        }

        @Override
        public CompletableFuture<class_5513$class_5837> filterText(String text) {
            return CompletableFuture.completedFuture(class_5513$class_5837.method_33802(text));
        }

        @Override
        public CompletableFuture<List<class_5513$class_5837>> filterTexts(List<String> texts) {
            return CompletableFuture.completedFuture(texts.stream().map(class_5513$class_5837::method_33802).collect(ImmutableList.toImmutableList()));
        }
    };

    void onConnect();

    void onDisconnect();

    CompletableFuture<class_5513$class_5837> filterText(String text);

    CompletableFuture<List<class_5513$class_5837>> filterTexts(List<String> texts);
}

