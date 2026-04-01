package net.minecraft.world.entity.livingblock.cognition;

import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

public interface Intent<V> {
    void update(V value);

    void clear();

    static <V> Intent<V> consuming(final Consumer<@Nullable V> update, final @Nullable V clearValue) {
        return new Intent<V>() {
            @Override
            public void update(final V value) {
                update.accept(value);
            }

            @Override
            public void clear() {
                update.accept(clearValue);
            }
        };
    }

    record None<V>() implements Intent<V> {
        @Override
        public void update(final V value) {
        }

        @Override
        public void clear() {
        }
    }
}

