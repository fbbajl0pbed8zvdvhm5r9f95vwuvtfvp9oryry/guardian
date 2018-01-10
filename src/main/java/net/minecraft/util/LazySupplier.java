package net.minecraft.util;

import java.util.function.Supplier;

public class LazySupplier<T> {
    private Supplier<T> delegate;
    private T value;

    public LazySupplier(Supplier<T> supplier) {
        this.delegate = supplier;
    }

    public T get() {
        Supplier<T> supplier = this.delegate;
        if (supplier != null) {
            this.value = supplier.get();
            this.delegate = null;
        }

        return this.value;
    }
}

