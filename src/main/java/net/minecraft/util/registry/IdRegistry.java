package net.minecraft.util.registry;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;
import net.minecraft.util.IdObjectIterable;

public class IdRegistry<K, V> extends MappedRegistry<K, V> implements IdObjectIterable<V> {
    protected final CrudeIncrementalIntIdentityHashMap<V> ids = new CrudeIncrementalIntIdentityHashMap(256);
    protected final Map<V, K> keys = ((BiMap)this.entries).inverse();
    private int nextId;

    public void register(int i, K object, V object2) {
        this.ids.put(object2, i);
        super.put(object, object2);
        if (this.nextId <= i) {
            this.nextId = i + 1;
        }
    }

    @Override
    public void put(K object, V object2) {
        this.register(this.nextId, object, object2);
    }

    @Override
    protected Map<K, V> createMap() {
        return HashBiMap.create();
    }

    @Nullable
    @Override
    public V get(@Nullable K object) {
        return super.get(object);
    }

    @Nullable
    public K getKey(V object) {
        return this.keys.get(object);
    }

    @Override
    public boolean containsKey(K object) {
        return super.containsKey(object);
    }

    public int getId(@Nullable V object) {
        return this.ids.getId(object);
    }

    @Nullable
    public V get(int i) {
        return this.ids.get(i);
    }

    @Override
    public Iterator<V> iterator() {
        return this.ids.iterator();
    }
}

