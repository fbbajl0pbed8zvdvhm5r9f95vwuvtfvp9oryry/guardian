package net.minecraft.world.entity.livingblock.cognition;

public interface Prize<V> {
    V get();

    void forget();

    boolean exists();

    record None<V>() implements Prize<V> {
        @Override
        public V get() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void forget() {
        }

        @Override
        public boolean exists() {
            return false;
        }
    }
}

