package net.minecraft.util.registry;

import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MappedRegistry<K, V> implements Registry<K, V> {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Map<K, V> entries = this.createMap();

    protected Map<K, V> createMap() {
        return Maps.newHashMap();
    }

    @Override
    public V get(K object) {
        return this.entries.get(object);
    }

    @Override
    public void put(K object, V object2) {
        Validate.notNull(object);
        Validate.notNull(object2);
        if (this.entries.containsKey(object)) {
            LOGGER.debug("Adding duplicate key '" + object + "' to registry");
        }

        this.entries.put(object, object2);
    }

    public Set<K> keySet() {
        return Collections.unmodifiableSet(this.entries.keySet());
    }

    public boolean containsKey(K object) {
        return this.entries.containsKey(object);
    }

    @Override
    public Iterator<V> iterator() {
        return this.entries.values().iterator();
    }
}

