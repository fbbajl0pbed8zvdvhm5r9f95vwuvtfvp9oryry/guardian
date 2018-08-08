package net.minecraft.util.registry;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class IdRegistry<V> implements Registry<V> {
    protected static final Logger LOGGER = LogManager.getLogger();
    protected final CrudeIncrementalIntIdentityHashMap<V> ids = new CrudeIncrementalIntIdentityHashMap<>(256);
    protected final BiMap<Identifier, V> values = HashBiMap.create();
    protected Object[] cache;
    private int nextId;

    @Override
    public void register(int i, Identifier identifier, V object) {
        this.ids.put(object, i);
        Validate.notNull(identifier);
        Validate.notNull(object);
        this.cache = null;
        if (this.values.containsKey(identifier)) {
            LOGGER.debug("Adding duplicate key '{}' to registry", identifier);
        }

        this.values.put(identifier, object);
        if (this.nextId <= i) {
            this.nextId = i + 1;
        }
    }

    @Override
    public void register(Identifier identifier, V object) {
        this.register(this.nextId, identifier, object);
    }

    @Nullable
    @Override
    public Identifier getKey(V object) {
        return this.values.inverse().get(object);
    }

    @Override
    public V getOrDefault(@Nullable Identifier identifier) {
        throw new UnsupportedOperationException("No default value");
    }

    @Override
    public Identifier getDefaultKey() {
        throw new UnsupportedOperationException("No default key");
    }

    @Override
    public int getId(@Nullable V object) {
        return this.ids.getId(object);
    }

    @Nullable
    @Override
    public V get(int i) {
        return this.ids.get(i);
    }

    @Override
    public Iterator<V> iterator() {
        return this.ids.iterator();
    }

    @Nullable
    @Override
    public V get(@Nullable Identifier identifier) {
        return this.values.get(identifier);
    }

    @Override
    public Set<Identifier> keySet() {
        return Collections.unmodifiableSet(this.values.keySet());
    }

    @Override
    public boolean isEmpty() {
        return this.values.isEmpty();
    }

    @Nullable
    @Override
    public V pick(Random random) {
        if (this.cache == null) {
            Collection<?> collection = this.values.values();
            if (collection.isEmpty()) {
                return null;
            }

            this.cache = collection.toArray(new Object[collection.size()]);
        }

        return (V)this.cache[random.nextInt(this.cache.length)];
    }

    @Override
    public boolean containsKey(Identifier identifier) {
        return this.values.containsKey(identifier);
    }
}

