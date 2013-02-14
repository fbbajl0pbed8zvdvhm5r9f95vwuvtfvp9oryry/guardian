package net.minecraft.util.registry;

public class DefaultedRegistry<K, V> extends MappedRegistry<K, V> {
    private final V defaultValue;

    public DefaultedRegistry(V var1) {
        this.defaultValue = (V)var1;
    }

    @Override
    public V get(K var1) {
        Object var2 = super.get((K)var1);
        return (V)(var2 == null ? this.defaultValue : var2);
    }
}

