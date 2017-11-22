package net.minecraft.stat;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.IdRegistry;

public class StatType<T> implements Iterable<Stat<T>> {
    private final IdRegistry<Identifier, T> registry;
    private final Map<T, Stat<T>> stats = new IdentityHashMap<>();

    public StatType(IdRegistry<Identifier, T> idRegistry) {
        this.registry = idRegistry;
    }

    @Environment(EnvType.CLIENT)
    public boolean contains(T object) {
        return this.stats.containsKey(object);
    }

    public Stat<T> get(T object, StatFormatter statFormatter) {
        return this.stats.computeIfAbsent(object, objectx -> new Stat<>(this, (T)objectx, statFormatter));
    }

    public IdRegistry<Identifier, T> getRegistry() {
        return this.registry;
    }

    @Environment(EnvType.CLIENT)
    public int size() {
        return this.stats.size();
    }

    @Override
    public Iterator<Stat<T>> iterator() {
        return this.stats.values().iterator();
    }

    public Stat<T> get(T object) {
        return this.get(object, StatFormatter.DEFAULT);
    }

    @Environment(EnvType.CLIENT)
    public String getTranslationKey() {
        return "stat_type." + Stats.BY_KEY.getKey(this).toString().replace(':', '.');
    }
}

