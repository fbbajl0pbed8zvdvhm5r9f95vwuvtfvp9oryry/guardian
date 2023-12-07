package net.minecraft.client.searchtree;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface PlainTextSearchTree<T> {
    static <T> PlainTextSearchTree<T> empty() {
        return query -> List.of();
    }

    static <T> PlainTextSearchTree<T> create(List<T> contents, Function<T, Stream<String>> idGetter) {
        if (contents.isEmpty()) {
            return empty();
        }

        SuffixArray<T> suffixArray = new SuffixArray<>();

        for (T object : contents) {
            idGetter.apply(object).forEach(contentsx -> suffixArray.add(object, contentsx.toLowerCase(Locale.ROOT)));
        }

        suffixArray.generate();
        return suffixArray::search;
    }

    List<T> search(String query);
}

