package net.minecraft.util.registry;

import java.util.Random;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;

public class DefaultedIdRegistry<T> extends IdRegistry<T> {
    private final Identifier defaultId;
    private T defaultValue;

    public DefaultedIdRegistry(String string) {
        this.defaultId = new Identifier(string);
    }

    @Override
    public <V extends T> V m_26252208(int i, Identifier identifier, V object) {
        if (this.defaultId.equals(identifier)) {
            this.defaultValue = (T)object;
        }

        return super.m_26252208(i, identifier, object);
    }

    @Override
    public int getId(@Nullable T object) {
        int i = super.getId(object);
        return i == -1 ? super.getId(this.defaultValue) : i;
    }

    @Nonnull
    @Override
    public Identifier getKey(T object) {
        Identifier identifier = super.getKey(object);
        return identifier == null ? this.defaultId : identifier;
    }

    @Nonnull
    @Override
    public T getOrDefault(@Nullable Identifier identifier) {
        T object = super.getOrDefault(identifier);
        return object == null ? this.defaultValue : object;
    }

    @Nonnull
    @Override
    public T get(int i) {
        T object = super.get(i);
        return object == null ? this.defaultValue : object;
    }

    @Nonnull
    @Override
    public T pick(Random random) {
        T object = super.pick(random);
        return object == null ? this.defaultValue : object;
    }

    public Identifier m_72737322() {
        return this.defaultId;
    }
}

