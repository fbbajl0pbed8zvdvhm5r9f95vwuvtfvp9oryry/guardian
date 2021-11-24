package net.minecraft.util;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import java.util.Arrays;
import java.util.Iterator;
import javax.annotation.Nullable;
import net.minecraft.core.IdMap;

public class CrudeIncrementalIntIdentityHashBiMap<K> implements IdMap<K> {
    private static final int NOT_FOUND = -1;
    private static final Object EMPTY_SLOT = null;
    private static final float LOADFACTOR = 0.8F;
    private K[] keys;
    private int[] values;
    private K[] byId;
    private int nextId;
    private int size;

    private CrudeIncrementalIntIdentityHashBiMap(int i) {
        this.keys = new Object[i];
        this.values = new int[i];
        this.byId = new Object[i];
    }

    private CrudeIncrementalIntIdentityHashBiMap(K[] objects, int[] is, K[] objects2, int i, int j) {
        this.keys = objects;
        this.values = is;
        this.byId = objects2;
        this.nextId = i;
        this.size = j;
    }

    public static <A> CrudeIncrementalIntIdentityHashBiMap<A> create(int i) {
        return new CrudeIncrementalIntIdentityHashBiMap((int)((float)i / 0.8F));
    }

    public int getId(@Nullable K object) {
        return this.getValue(this.indexOf(object, this.hash(object)));
    }

    @Nullable
    public K byId(int i) {
        return i >= 0 && i < this.byId.length ? this.byId[i] : null;
    }

    private int getValue(int i) {
        return i == -1 ? -1 : this.values[i];
    }

    public boolean contains(K object) {
        return this.getId(object) != -1;
    }

    public boolean contains(int i) {
        return this.byId(i) != null;
    }

    public int add(K object) {
        int i = this.nextId();
        this.addMapping(object, i);
        return i;
    }

    private int nextId() {
        while(this.nextId < this.byId.length && this.byId[this.nextId] != null) {
            ++this.nextId;
        }

        return this.nextId;
    }

    private void grow(int i) {
        K[] objects = this.keys;
        int[] is = this.values;
        CrudeIncrementalIntIdentityHashBiMap<K> crudeIncrementalIntIdentityHashBiMap = new CrudeIncrementalIntIdentityHashBiMap(i);

        for(int j = 0; j < objects.length; ++j) {
            if (objects[j] != null) {
                crudeIncrementalIntIdentityHashBiMap.addMapping(objects[j], is[j]);
            }
        }

        this.keys = crudeIncrementalIntIdentityHashBiMap.keys;
        this.values = crudeIncrementalIntIdentityHashBiMap.values;
        this.byId = crudeIncrementalIntIdentityHashBiMap.byId;
        this.nextId = crudeIncrementalIntIdentityHashBiMap.nextId;
        this.size = crudeIncrementalIntIdentityHashBiMap.size;
    }

    public void addMapping(K object, int i) {
        int j = Math.max(i, this.size + 1);
        int k;
        if ((float)j >= (float)this.keys.length * 0.8F) {
            for(k = this.keys.length << 1; k < i; k <<= 1) {
            }

            this.grow(k);
        }

        k = this.findEmpty(this.hash(object));
        this.keys[k] = object;
        this.values[k] = i;
        this.byId[i] = object;
        ++this.size;
        if (i == this.nextId) {
            ++this.nextId;
        }

    }

    private int hash(@Nullable K object) {
        return (Mth.murmurHash3Mixer(System.identityHashCode(object)) & Integer.MAX_VALUE) % this.keys.length;
    }

    private int indexOf(@Nullable K object, int i) {
        int k;
        for(k = i; k < this.keys.length; ++k) {
            if (this.keys[k] == object) {
                return k;
            }

            if (this.keys[k] == EMPTY_SLOT) {
                return -1;
            }
        }

        for(k = 0; k < i; ++k) {
            if (this.keys[k] == object) {
                return k;
            }

            if (this.keys[k] == EMPTY_SLOT) {
                return -1;
            }
        }

        return -1;
    }

    private int findEmpty(int i) {
        int k;
        for(k = i; k < this.keys.length; ++k) {
            if (this.keys[k] == EMPTY_SLOT) {
                return k;
            }
        }

        for(k = 0; k < i; ++k) {
            if (this.keys[k] == EMPTY_SLOT) {
                return k;
            }
        }

        throw new RuntimeException("Overflowed :(");
    }

    public Iterator<K> iterator() {
        return Iterators.filter(Iterators.forArray(this.byId), (Predicate)Predicates.notNull());
    }

    public void clear() {
        Arrays.fill(this.keys, (Object)null);
        Arrays.fill(this.byId, (Object)null);
        this.nextId = 0;
        this.size = 0;
    }

    public int size() {
        return this.size;
    }

    public CrudeIncrementalIntIdentityHashBiMap<K> copy() {
        return new CrudeIncrementalIntIdentityHashBiMap((Object[])this.keys.clone(), (int[])this.values.clone(), (Object[])this.byId.clone(), this.nextId, this.size);
    }
}

