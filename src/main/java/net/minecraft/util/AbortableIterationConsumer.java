package net.minecraft.util;

import java.util.function.Consumer;

@FunctionalInterface
public interface AbortableIterationConsumer<T> {
    AbortableIterationConsumer.Continuation accept(T value);

    static <T> AbortableIterationConsumer<T> forConsumer(Consumer<T> consumer) {
        return value -> {
            consumer.accept(value);
            return AbortableIterationConsumer.Continuation.CONTINUE;
        };
    }

    enum Continuation {
        CONTINUE,
        ABORT;

        public boolean shouldAbort() {
            return this == ABORT;
        }
    }
}

