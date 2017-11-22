package net.minecraft.util.registry;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MappedRegistry<K, V> implements Registry<K, V> {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Map<K, V> entries = this.createMap();
    private Object[] randomCache;

    protected Map<K, V> createMap() {
        return Maps.newHashMap();
    }

    @Nullable
    @Override
    public V get(@Nullable K object) {
        return this.entries.get(object);
    }

    @Override
    public void put(K object, V object2) {
        Validate.notNull(object);
        Validate.notNull(object2);
        this.randomCache = null;
        if (this.entries.containsKey(object)) {
            LOGGER.debug("Adding duplicate key '{}' to registry", object);
        }

        this.entries.put(object, object2);
    }

    public Set<K> m_64981899() {
        return Collections.unmodifiableSet(this.entries.keySet());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    @Nullable
    public V getRandom(Random random) {
        if (this.randomCache == null) {
            Collection<?> collection = this.entries.values();
            if (collection.isEmpty()) {
                return null;
            }

            this.randomCache = collection.toArray(new Object[collection.size()]);
        }

        return (V)this.randomCache[random.nextInt(this.randomCache.length)];
    }

    public boolean containsKey(K object) {
        return this.entries.containsKey(object);
    }

    @Override
    public Iterator<V> iterator() {
        return this.entries.values().iterator();
    }
}

