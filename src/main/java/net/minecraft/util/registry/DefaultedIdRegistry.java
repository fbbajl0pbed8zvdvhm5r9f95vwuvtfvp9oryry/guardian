package net.minecraft.util.registry;

import java.util.Random;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.Validate;

public class DefaultedIdRegistry<K, V> extends IdRegistry<K, V> {
    private final K defaultKey;
    private V defaultValue;

    public DefaultedIdRegistry(K object) {
        this.defaultKey = object;
    }

    @Override
    public void register(int i, K object, V object2) {
        if (this.defaultKey.equals(object)) {
            this.defaultValue = object2;
        }

        super.register(i, object, object2);
    }

    public void validate() {
        Validate.notNull(this.defaultValue, "Missing default of DefaultedMappedRegistry: " + this.defaultKey);
    }

    @Override
    public int getId(V object) {
        int i = super.getId(object);
        return i == -1 ? super.getId(this.defaultValue) : i;
    }

    @Nonnull
    @Override
    public K getKey(V object) {
        K object2 = super.getKey(object);
        return object2 == null ? this.defaultKey : object2;
    }

    @Nonnull
    @Override
    public V get(@Nullable K object) {
        V object2 = super.get(object);
        return object2 == null ? this.defaultValue : object2;
    }

    @Nonnull
    @Override
    public V get(int i) {
        V object = super.get(i);
        return object == null ? this.defaultValue : object;
    }

    @Nonnull
    @Override
    public V getRandom(Random random) {
        V object = super.getRandom(random);
        return object == null ? this.defaultValue : object;
    }
}

