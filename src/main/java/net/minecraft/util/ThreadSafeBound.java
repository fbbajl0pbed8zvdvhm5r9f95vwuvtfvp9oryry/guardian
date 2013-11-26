package net.minecraft.util;

import java.lang.reflect.Array;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ThreadSafeBound {
    private final Object[] data;
    private final Class clazz;
    private final ReadWriteLock readWriteLock = new ReentrantReadWriteLock();
    private int lastReadIndex;
    private int lastWrittenIndex;

    public ThreadSafeBound(Class var1, int var2) {
        this.clazz = var1;
        this.data = (Object[])Array.newInstance(var1, var2);
    }

    public Object add(Object var1) {
        this.readWriteLock.writeLock().lock();
        this.data[this.lastWrittenIndex] = var1;
        this.lastWrittenIndex = (this.lastWrittenIndex + 1) % this.size();
        if (this.lastReadIndex < this.size()) {
            this.lastReadIndex++;
        }

        this.readWriteLock.writeLock().unlock();
        return var1;
    }

    public int size() {
        this.readWriteLock.readLock().lock();
        int var1 = this.data.length;
        this.readWriteLock.readLock().unlock();
        return var1;
    }

    public Object[] copyAndGetData() {
        Object[] var1 = (Object[])Array.newInstance(this.clazz, this.lastReadIndex);
        this.readWriteLock.readLock().lock();

        for (int var2 = 0; var2 < this.lastReadIndex; var2++) {
            int var3 = (this.lastWrittenIndex - this.lastReadIndex + var2) % this.size();
            if (var3 < 0) {
                var3 += this.size();
            }

            var1[var2] = this.data[var3];
        }

        this.readWriteLock.readLock().unlock();
        return var1;
    }
}

