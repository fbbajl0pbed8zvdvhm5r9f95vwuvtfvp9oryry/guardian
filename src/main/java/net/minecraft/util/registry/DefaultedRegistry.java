package net.minecraft.util.registry;

public class DefaultedRegistry<K, V> extends MappedRegistry<K, V> {
    private final V defaultValue;

    public DefaultedRegistry(V object) {
        this.defaultValue = object;
    }

    @Override
    public V get(K object) {
        V object2 = super.get(object);
        return object2 == null ? this.defaultValue : object2;
    }
}

