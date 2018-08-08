package net.minecraft.util.registry;

import java.util.Random;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;

public class DefaultedIdRegistry<V> extends IdRegistry<V> {
    private final Identifier defaultId;
    private V defaultValue;

    public DefaultedIdRegistry(Identifier identifier) {
        this.defaultId = identifier;
    }

    @Override
    public void register(int i, Identifier identifier, V object) {
        if (this.defaultId.equals(identifier)) {
            this.defaultValue = object;
        }

        super.register(i, identifier, object);
    }

    @Override
    public int getId(@Nullable V object) {
        int i = super.getId(object);
        return i == -1 ? super.getId(this.defaultValue) : i;
    }

    @Override
    public Identifier getKey(V object) {
        Identifier identifier = super.getKey(object);
        return identifier == null ? this.defaultId : identifier;
    }

    @Override
    public V getOrDefault(@Nullable Identifier identifier) {
        V object = this.get(identifier);
        return object == null ? this.defaultValue : object;
    }

    @Nonnull
    @Override
    public V get(int i) {
        V object = super.get(i);
        return object == null ? this.defaultValue : object;
    }

    @Nonnull
    @Override
    public V pick(Random random) {
        V object = super.pick(random);
        return object == null ? this.defaultValue : object;
    }

    @Override
    public Identifier getDefaultKey() {
        return this.defaultId;
    }
}

