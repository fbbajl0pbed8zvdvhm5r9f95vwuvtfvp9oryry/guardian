package net.minecraft.util;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class RewindableStream<T> {
    final List<T> cache = Lists.newArrayList();
    final Spliterator<T> source;

    public RewindableStream(Stream<T> stream) {
        this.source = stream.spliterator();
    }

    public Stream<T> getStream() {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<T>(Long.MAX_VALUE, 0) {
            private int index;

            public boolean tryAdvance(Consumer<? super T> consumer) {
                while(true) {
                    if (this.index >= RewindableStream.this.cache.size()) {
                        Spliterator var10000 = RewindableStream.this.source;
                        List var10001 = RewindableStream.this.cache;
                        Objects.requireNonNull(var10001);
                        if (var10000.tryAdvance(var10001::add)) {
                            continue;
                        }

                        return false;
                    }

                    consumer.accept(RewindableStream.this.cache.get(this.index++));
                    return true;
                }
            }
        }, false);
    }
}

