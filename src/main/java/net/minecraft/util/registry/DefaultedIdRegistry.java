package net.minecraft.util.registry;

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
        Validate.notNull(this.defaultKey);
    }

    @Override
    public V get(K object) {
        V object2 = super.get(object);
        return object2 == null ? this.defaultValue : object2;
    }

    @Override
    public V get(int i) {
        V object = super.get(i);
        return object == null ? this.defaultValue : object;
    }
}

