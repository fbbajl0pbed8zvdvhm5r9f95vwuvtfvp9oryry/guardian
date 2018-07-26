package net.minecraft.command.argument;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Collection;
import java.util.Spliterator;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DimensionTypeArgument<T> implements ObjectSet<T> {
    private static final Logger f_96017855 = LogManager.getLogger();
    private volatile boolean f_01233288 = false;
    private final ReentrantLock f_02551112 = new ReentrantLock();
    private final ObjectLinkedOpenHashSet<T> f_46325298 = new ObjectLinkedOpenHashSet<T>() {
        @Override
        protected void rehash(int i) {
            DimensionTypeArgument.this.f_02551112.lock();

            try {
                super.rehash(i);
                DimensionTypeArgument.this.f_01233288 = false;
            } finally {
                DimensionTypeArgument.this.f_02551112.unlock();
            }
        }
    };

    public ObjectListIterator<T> iterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ObjectIterator<T> objectIterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(Object object) {
        this.f_02551112.lock();

        try {
            this.f_01233288 = false;
            return this.f_46325298.remove(object);
        } finally {
            this.f_02551112.unlock();
        }
    }

    @Override
    public <T1> T1[] toArray(T1[] objects) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int size() {
        this.f_02551112.lock();

        try {
            return this.f_46325298.size();
        } finally {
            this.f_02551112.unlock();
        }
    }

    @Override
    public boolean isEmpty() {
        this.f_02551112.lock();

        try {
            return this.f_46325298.isEmpty();
        } finally {
            this.f_02551112.unlock();
        }
    }

    @Override
    public boolean contains(Object object) {
        this.f_02551112.lock();

        try {
            return this.f_46325298.contains(object);
        } finally {
            this.f_02551112.unlock();
        }
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(T object) {
        this.f_02551112.lock();

        try {
            this.f_01233288 = false;
            return this.f_46325298.add(object);
        } finally {
            this.f_02551112.unlock();
        }
    }

    @Override
    public boolean containsAll(Collection<?> collection) {
        this.f_02551112.lock();

        try {
            return this.f_46325298.containsAll(collection);
        } finally {
            this.f_02551112.unlock();
        }
    }

    @Override
    public boolean addAll(Collection<? extends T> collection) {
        this.f_02551112.lock();

        try {
            this.f_01233288 = false;
            return this.f_46325298.addAll(collection);
        } finally {
            this.f_02551112.unlock();
        }
    }

    @Override
    public boolean removeAll(Collection<?> collection) {
        this.f_02551112.lock();

        try {
            this.f_01233288 = false;
            return this.f_46325298.removeAll(collection);
        } finally {
            this.f_02551112.unlock();
        }
    }

    @Override
    public boolean removeIf(Predicate<? super T> predicate) {
        this.f_02551112.lock();

        try {
            this.f_01233288 = false;
            return this.f_46325298.removeIf(predicate);
        } finally {
            this.f_02551112.unlock();
        }
    }

    @Override
    public boolean retainAll(Collection<?> collection) {
        this.f_02551112.lock();

        try {
            this.f_01233288 = false;
            return this.f_46325298.retainAll(collection);
        } finally {
            this.f_02551112.unlock();
        }
    }

    @Override
    public void clear() {
        this.f_02551112.lock();

        try {
            this.f_01233288 = false;
            this.f_46325298.clear();
        } finally {
            this.f_02551112.unlock();
        }
    }

    @Override
    public Spliterator<T> spliterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<T> stream() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<T> parallelStream() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(Consumer<? super T> consumer) {
        throw new UnsupportedOperationException();
    }

    public void m_65677514(Predicate<? super T> predicate) {
        this.f_02551112.lock();

        try {
            if (this.f_01233288) {
                throw new IllegalStateException("Concurrent iteration is not supported");
            }

            this.f_01233288 = true;
            ObjectListIterator<T> objectListIterator = this.f_46325298.iterator();

            while (objectListIterator.hasNext()) {
                int i = objectListIterator.nextIndex();
                T object = objectListIterator.next();
                this.f_02551112.unlock();

                boolean bl;
                try {
                    bl = predicate.test(object);
                } finally {
                    this.f_02551112.lock();
                }

                if (this.f_01233288) {
                    if (!bl) {
                        objectListIterator.remove();
                    }
                } else {
                    if (!bl) {
                        if (this.f_46325298.contains(object)) {
                            objectListIterator = this.f_46325298.iterator(object);
                            objectListIterator.next();
                            objectListIterator.remove();
                        } else {
                            f_96017855.warn("Replaying the iteration because the element was removed while iterating " + object);
                            objectListIterator = this.f_46325298.iterator();

                            for (int j = 0; j < i; j++) {
                                objectListIterator.next();
                            }
                        }
                    } else {
                        objectListIterator = this.f_46325298.iterator(object);
                    }

                    this.f_01233288 = true;
                }
            }

            this.f_01233288 = false;
        } finally {
            this.f_02551112.unlock();
        }
    }
}

