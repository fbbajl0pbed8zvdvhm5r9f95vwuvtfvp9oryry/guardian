package net.minecraft.util;

import java.util.function.BiConsumer;
import javax.annotation.Nullable;

public interface Task<K, T extends Task<K, T>> {
    @Nullable
    T getParent();

    void prepare(K object, BiConsumer<K, T> biConsumer);
}

