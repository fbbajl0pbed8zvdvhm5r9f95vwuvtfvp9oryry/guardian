package net.minecraft.util.registry;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_06803903;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class IdRegistry<T> extends C_06803903<T> {
    protected static final Logger LOGGER = LogManager.getLogger();
    protected final CrudeIncrementalIntIdentityHashMap<T> ids = new CrudeIncrementalIntIdentityHashMap<>(256);
    protected final BiMap<Identifier, T> values = HashBiMap.create();
    protected Object[] cache;
    private int nextId;

    @Override
    public <V extends T> V m_26252208(int i, Identifier identifier, V object) {
        this.ids.put((T)object, i);
        Validate.notNull(identifier);
        Validate.notNull(object);
        this.cache = null;
        if (this.values.containsKey(identifier)) {
            LOGGER.debug("Adding duplicate key '{}' to registry", identifier);
        }

        this.values.put(identifier, (T)object);
        if (this.nextId <= i) {
            this.nextId = i + 1;
        }

        return object;
    }

    @Override
    public <V extends T> V m_30368144(Identifier identifier, V object) {
        return this.m_26252208(this.nextId, identifier, object);
    }

    @Nullable
    @Override
    public Identifier getKey(T object) {
        return this.values.inverse().get(object);
    }

    @Override
    public int getId(@Nullable T object) {
        return this.ids.getId(object);
    }

    @Nullable
    @Override
    public T get(int i) {
        return this.ids.get(i);
    }

    @Override
    public Iterator<T> iterator() {
        return this.ids.iterator();
    }

    @Nullable
    @Override
    public T getOrDefault(@Nullable Identifier identifier) {
        return this.values.get(identifier);
    }

    @Override
    public Optional<T> m_45772998(@Nullable Identifier identifier) {
        return Optional.ofNullable(this.values.get(identifier));
    }

    @Override
    public Set<Identifier> keySet() {
        return Collections.unmodifiableSet(this.values.keySet());
    }

    @Override
    public boolean m_59869255() {
        return this.values.isEmpty();
    }

    @Nullable
    @Override
    public T pick(Random random) {
        if (this.cache == null) {
            Collection<?> collection = this.values.values();
            if (collection.isEmpty()) {
                return null;
            }

            this.cache = collection.toArray(new Object[collection.size()]);
        }

        return (T)this.cache[random.nextInt(this.cache.length)];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean containsKey(Identifier identifier) {
        return this.values.containsKey(identifier);
    }
}

