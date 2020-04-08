package net.minecraft.core;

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
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MappedRegistry<T> extends WritableRegistry<T> {
    protected static final Logger LOGGER = LogManager.getLogger();
    protected final CrudeIncrementalIntIdentityHashBiMap<T> map = new CrudeIncrementalIntIdentityHashBiMap(256);
    protected final BiMap<ResourceLocation, T> storage = HashBiMap.create();
    protected Object[] randomCache;
    private int nextId;

    public <V extends T> V registerMapping(int i, ResourceLocation resourceLocation, V object) {
        this.map.addMapping(object, i);
        Validate.notNull(resourceLocation);
        Validate.notNull(object);
        this.randomCache = null;
        if (this.storage.containsKey(resourceLocation)) {
            LOGGER.debug((String)"Adding duplicate key '{}' to registry", (Object)resourceLocation);
        }

        this.storage.put(resourceLocation, object);
        if (this.nextId <= i) {
            this.nextId = i + 1;
        }

        return object;
    }

    public <V extends T> V register(ResourceLocation resourceLocation, V object) {
        return this.registerMapping(this.nextId, resourceLocation, object);
    }

    @Nullable
    public ResourceLocation getKey(T object) {
        return (ResourceLocation)this.storage.inverse().get(object);
    }

    public int getId(@Nullable T object) {
        return this.map.getId(object);
    }

    @Nullable
    public T byId(int i) {
        return this.map.byId(i);
    }

    public Iterator<T> iterator() {
        return this.map.iterator();
    }

    @Nullable
    public T get(@Nullable ResourceLocation resourceLocation) {
        return this.storage.get(resourceLocation);
    }

    public Optional<T> getOptional(@Nullable ResourceLocation resourceLocation) {
        return Optional.ofNullable(this.storage.get(resourceLocation));
    }

    public Set<ResourceLocation> keySet() {
        return Collections.unmodifiableSet(this.storage.keySet());
    }

    public boolean isEmpty() {
        return this.storage.isEmpty();
    }

    @Nullable
    public T getRandom(Random random) {
        if (this.randomCache == null) {
            Collection<?> collection = this.storage.values();
            if (collection.isEmpty()) {
                return null;
            }

            this.randomCache = collection.toArray(new Object[collection.size()]);
        }

        return Util.getRandom(this.randomCache, random);
    }

    @Environment(EnvType.CLIENT)
    public boolean containsKey(ResourceLocation resourceLocation) {
        return this.storage.containsKey(resourceLocation);
    }
}

