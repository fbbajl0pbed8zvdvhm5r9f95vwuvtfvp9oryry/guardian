package net.minecraft.util;

import it.unimi.dsi.fastutil.longs.Long2LongLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Map;

public class Long2ObjectCache<T> extends Long2ObjectOpenHashMap<T> {
    private final int lifespan;
    private final Long2LongMap expiration = new Long2LongLinkedOpenHashMap();

    public Long2ObjectCache(int i, int j) {
        super(i);
        this.lifespan = j;
    }

    private void refresh(long l) {
        long m = Utils.getTimeMillis();
        this.expiration.put(l, m);
        ObjectIterator<Long2LongMap.Entry> objectIterator = this.expiration.long2LongEntrySet().iterator();

        while (objectIterator.hasNext()) {
            Long2LongMap.Entry entry = objectIterator.next();
            T object = (T)super.get(entry.getLongKey());
            if (m - entry.getLongValue() <= this.lifespan) {
                break;
            }

            if (object != null && this.expires(object)) {
                super.remove(entry.getLongKey());
                objectIterator.remove();
            }
        }
    }

    protected boolean expires(T object) {
        return true;
    }

    @Override
    public T put(long l, T object) {
        this.refresh(l);
        return super.put(l, object);
    }

    @Override
    public T put(Long long_, T object) {
        this.refresh(long_);
        return super.put(long_, object);
    }

    @Override
    public T get(long l) {
        this.refresh(l);
        return (T)super.get(l);
    }

    @Override
    public T get(Long long_) {
        this.refresh(long_);
        return (T)super.get(long_);
    }

    @Override
    public void putAll(Map<? extends Long, ? extends T> map) {
        throw new RuntimeException("Not implemented");
    }

    @Override
    public T remove(long l) {
        throw new RuntimeException("Not implemented");
    }

    @Override
    public T remove(Object object) {
        throw new RuntimeException("Not implemented");
    }
}

