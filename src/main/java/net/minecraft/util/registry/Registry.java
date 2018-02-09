package net.minecraft.util.registry;

import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Registry<K, V> extends Iterable<V> {
    @Nullable
    @Environment(EnvType.CLIENT)
    V get(K object);

    void put(K object, V object2);

    default Stream<V> m_11339468() {
        return StreamSupport.stream(this.spliterator(), false);
    }

    @Environment(EnvType.CLIENT)
    boolean isEmpty();
}

