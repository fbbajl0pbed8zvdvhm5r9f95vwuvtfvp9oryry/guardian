package net.minecraft.stats;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

public class StatType<T> implements Iterable<Stat<T>> {
    private final Registry<T> registry;
    private final Map<T, Stat<T>> map = new IdentityHashMap<>();
    @Nullable
    @Environment(EnvType.CLIENT)
    private Component displayName;

    public StatType(Registry<T> registry) {
        this.registry = registry;
    }

    @Environment(EnvType.CLIENT)
    public boolean contains(T stat) {
        return this.map.containsKey(stat);
    }

    public Stat<T> get(T stat, StatFormatter formatter) {
        return this.map.computeIfAbsent(stat, statx -> new Stat<>(this, (T)statx, formatter));
    }

    public Registry<T> getRegistry() {
        return this.registry;
    }

    @Override
    public Iterator<Stat<T>> iterator() {
        return this.map.values().iterator();
    }

    public Stat<T> get(T stat) {
        return this.get(stat, StatFormatter.DEFAULT);
    }

    @Environment(EnvType.CLIENT)
    public String getTranslationKey() {
        return "stat_type." + Registry.STAT_TYPE.getKey(this).toString().replace(':', '.');
    }

    @Environment(EnvType.CLIENT)
    public Component getDisplayName() {
        if (this.displayName == null) {
            this.displayName = new TranslatableComponent(this.getTranslationKey());
        }

        return this.displayName;
    }
}

