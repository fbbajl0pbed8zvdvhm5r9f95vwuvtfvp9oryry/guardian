package net.minecraft.util;

import java.lang.reflect.Array;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ThreadSafeBuffer<T> {
    private final T[] buffer;
    private final Class<? extends T> type;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private int size;
    private int head;

    public ThreadSafeBuffer(Class<? extends T> class_, int i) {
        this.type = class_;
        this.buffer = (T[])((Object[])Array.newInstance(class_, i));
    }

    public T add(T object) {
        this.lock.writeLock().lock();
        this.buffer[this.head] = object;
        this.head = (this.head + 1) % this.capacity();
        if (this.size < this.capacity()) {
            this.size++;
        }

        this.lock.writeLock().unlock();
        return object;
    }

    public int capacity() {
        this.lock.readLock().lock();
        int i = this.buffer.length;
        this.lock.readLock().unlock();
        return i;
    }

    public T[] array() {
        T[] objects = (T[])((Object[])Array.newInstance(this.type, this.size));
        this.lock.readLock().lock();

        for (int i = 0; i < this.size; i++) {
            int j = (this.head - this.size + i) % this.capacity();
            if (j < 0) {
                j += this.capacity();
            }

            objects[i] = this.buffer[j];
        }

        this.lock.readLock().unlock();
        return objects;
    }
}

