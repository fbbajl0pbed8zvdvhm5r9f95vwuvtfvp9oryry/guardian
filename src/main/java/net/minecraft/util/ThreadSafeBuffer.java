package net.minecraft.util;

import java.lang.reflect.Array;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ThreadSafeBuffer {
    private final Object[] buffer;
    private final Class type;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private int size;
    private int head;

    public ThreadSafeBuffer(Class var1, int var2) {
        this.type = var1;
        this.buffer = (Object[])Array.newInstance(var1, var2);
    }

    public Object add(Object var1) {
        this.lock.writeLock().lock();
        this.buffer[this.head] = var1;
        this.head = (this.head + 1) % this.capacity();
        if (this.size < this.capacity()) {
            this.size++;
        }

        this.lock.writeLock().unlock();
        return var1;
    }

    public int capacity() {
        this.lock.readLock().lock();
        int var1 = this.buffer.length;
        this.lock.readLock().unlock();
        return var1;
    }

    public Object[] array() {
        Object[] var1 = (Object[])Array.newInstance(this.type, this.size);
        this.lock.readLock().lock();

        for (int var2 = 0; var2 < this.size; var2++) {
            int var3 = (this.head - this.size + var2) % this.capacity();
            if (var3 < 0) {
                var3 += this.capacity();
            }

            var1[var2] = this.buffer[var3];
        }

        this.lock.readLock().unlock();
        return var1;
    }
}

