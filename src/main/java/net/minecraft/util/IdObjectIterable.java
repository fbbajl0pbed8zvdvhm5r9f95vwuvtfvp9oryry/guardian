package net.minecraft.util;

import javax.annotation.Nullable;

public interface IdObjectIterable<T> extends Iterable<T> {
    @Nullable
    T get(int i);
}

