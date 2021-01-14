package net.minecraft.core;

import javax.annotation.Nullable;

public interface IdMap<T> extends Iterable<T> {
    /**
     * @return the integer ID used to identify the given object
     */
    int getId(T value);

    @Nullable
    T byId(int id);
}

