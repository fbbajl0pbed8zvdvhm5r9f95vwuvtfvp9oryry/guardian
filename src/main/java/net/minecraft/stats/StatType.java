package net.minecraft.stats;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

public class StatType<T> implements Iterable<Stat<T>> {
    private final Registry<T> registry;
    private final Map<T, Stat<T>> map = new IdentityHashMap();
    @Nullable
    private Component displayName;

    public StatType(Registry<T> registry) {
        this.registry = registry;
    }

    public boolean contains(T object) {
        return this.map.containsKey(object);
    }

    public Stat<T> get(T object, StatFormatter statFormatter) {
        return (Stat)this.map.computeIfAbsent(object, (objectx) -> {
            return new Stat(this, objectx, statFormatter);
        });
    }

    public Registry<T> getRegistry() {
        return this.registry;
    }

    public Iterator<Stat<T>> iterator() {
        return this.map.values().iterator();
    }

    public Stat<T> get(T object) {
        return this.get(object, StatFormatter.DEFAULT);
    }

    public String getTranslationKey() {
        String var10000 = BuiltInRegistries.STAT_TYPE.getKey(this).toString();
        return "stat_type." + var10000.replace(':', '.');
    }

    public Component getDisplayName() {
        if (this.displayName == null) {
            this.displayName = Component.translatable(this.getTranslationKey());
        }

        return this.displayName;
    }
}

