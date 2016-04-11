package net.minecraft.util;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import java.util.Arrays;
import java.util.Iterator;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

public class CrudeIncrementalIntIdentityHashMap<K> implements IdObjectIterable<K>, Iterable<K> {
    private static final Object NULL = null;
    private K[] keys;
    private int[] values;
    private K[] byId;
    private int nextId;
    private int size;

    public CrudeIncrementalIntIdentityHashMap(int i) {
        i = (int)(i / 0.8F);
        this.keys = (K[])(new Object[i]);
        this.values = new int[i];
        this.byId = (K[])(new Object[i]);
    }

    public int getId(K object) {
        return this.getValue(this.indexOf(object, this.hash(object)));
    }

    @Nullable
    public K get(int i) {
        return i >= 0 && i < this.byId.length ? this.byId[i] : null;
    }

    private int getValue(int i) {
        return i == -1 ? -1 : this.values[i];
    }

    public int add(K object) {
        int i = this.nextId();
        this.put(object, i);
        return i;
    }

    private int nextId() {
        while (this.nextId < this.byId.length && this.byId[this.nextId] != null) {
            this.nextId++;
        }

        return this.nextId;
    }

    private void grow(int i) {
        K[] objects = this.keys;
        int[] is = this.values;
        this.keys = (K[])(new Object[i]);
        this.values = new int[i];
        this.byId = (K[])(new Object[i]);
        this.nextId = 0;
        this.size = 0;

        for (int j = 0; j < objects.length; j++) {
            if (objects[j] != null) {
                this.put(objects[j], is[j]);
            }
        }
    }

    public void put(K object, int i) {
        int j = Math.max(i, this.size + 1);
        if (j >= this.keys.length * 0.8F) {
            int k = this.keys.length << 1;

            while (k < i) {
                k <<= 1;
            }

            this.grow(k);
        }

        int l = this.findEmpty(this.hash(object));
        this.keys[l] = object;
        this.values[l] = i;
        this.byId[i] = object;
        this.size++;
        if (i == this.nextId) {
            this.nextId++;
        }
    }

    private int hash(K object) {
        return (MathHelper.idealHash(System.identityHashCode(object)) & 2147483647) % this.keys.length;
    }

    private int indexOf(K object, int i) {
        for (int j = i; j < this.keys.length; j++) {
            if (this.keys[j] == object) {
                return j;
            }

            if (this.keys[j] == NULL) {
                return -1;
            }
        }

        for (int k = 0; k < i; k++) {
            if (this.keys[k] == object) {
                return k;
            }

            if (this.keys[k] == NULL) {
                return -1;
            }
        }

        return -1;
    }

    private int findEmpty(int i) {
        StringBuilder stringBuilder = new StringBuilder("");

        for (int j = i; j < this.keys.length; j++) {
            if (this.keys[j] == NULL) {
                return j;
            }

            stringBuilder.append(j).append(' ');
        }

        for (int k = 0; k < i; k++) {
            if (this.keys[k] == NULL) {
                return k;
            }

            stringBuilder.append(k).append(' ');
        }

        throw new RuntimeException("Overflowed :(");
    }

    @Override
    public Iterator<K> iterator() {
        return Iterators.filter(Iterators.forArray(this.byId), Predicates.notNull());
    }

    @Environment(EnvType.CLIENT)
    public void clear() {
        Arrays.fill(this.keys, null);
        Arrays.fill(this.byId, null);
        this.nextId = 0;
        this.size = 0;
    }

    public int size() {
        return this.size;
    }
}

