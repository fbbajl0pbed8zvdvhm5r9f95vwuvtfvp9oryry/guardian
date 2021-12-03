package net.minecraft.core;

import javax.annotation.Nullable;

public interface IdMap<T> extends Iterable<T> {
    int DEFAULT = -1;

    int getId(T var1);

    @Nullable
    T byId(int var1);

    default T byIdOrThrow(int i) {
        T object = this.byId(i);
        if (object == null) {
            throw new IllegalArgumentException("No value with id " + i);
        } else {
            return object;
        }
    }

    int size();
}

