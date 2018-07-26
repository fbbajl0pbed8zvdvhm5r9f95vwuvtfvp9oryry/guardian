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
    private static final Logger f_4426811 = LogManager.getLogger();
    private volatile boolean f_0719429 = false;
    private final ReentrantLock f_2500094 = new ReentrantLock();
    private final ObjectLinkedOpenHashSet<T> f_6151211 = new ObjectLinkedOpenHashSet<T>() {
        @Override
        protected void rehash(int i) {
            DimensionTypeArgument.this.f_2500094.lock();

            try {
                super.rehash(i);
                DimensionTypeArgument.this.f_0719429 = false;
            } finally {
                DimensionTypeArgument.this.f_2500094.unlock();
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
        this.f_2500094.lock();

        try {
            this.f_0719429 = false;
            return this.f_6151211.remove(object);
        } finally {
            this.f_2500094.unlock();
        }
    }

    @Override
    public <T1> T1[] toArray(T1[] objects) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int size() {
        this.f_2500094.lock();

        try {
            return this.f_6151211.size();
        } finally {
            this.f_2500094.unlock();
        }
    }

    @Override
    public boolean isEmpty() {
        this.f_2500094.lock();

        try {
            return this.f_6151211.isEmpty();
        } finally {
            this.f_2500094.unlock();
        }
    }

    @Override
    public boolean contains(Object object) {
        this.f_2500094.lock();

        try {
            return this.f_6151211.contains(object);
        } finally {
            this.f_2500094.unlock();
        }
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(T object) {
        this.f_2500094.lock();

        try {
            this.f_0719429 = false;
            return this.f_6151211.add(object);
        } finally {
            this.f_2500094.unlock();
        }
    }

    @Override
    public boolean containsAll(Collection<?> collection) {
        this.f_2500094.lock();

        try {
            return this.f_6151211.containsAll(collection);
        } finally {
            this.f_2500094.unlock();
        }
    }

    @Override
    public boolean addAll(Collection<? extends T> collection) {
        this.f_2500094.lock();

        try {
            this.f_0719429 = false;
            return this.f_6151211.addAll(collection);
        } finally {
            this.f_2500094.unlock();
        }
    }

    @Override
    public boolean removeAll(Collection<?> collection) {
        this.f_2500094.lock();

        try {
            this.f_0719429 = false;
            return this.f_6151211.removeAll(collection);
        } finally {
            this.f_2500094.unlock();
        }
    }

    @Override
    public boolean removeIf(Predicate<? super T> predicate) {
        this.f_2500094.lock();

        try {
            this.f_0719429 = false;
            return this.f_6151211.removeIf(predicate);
        } finally {
            this.f_2500094.unlock();
        }
    }

    @Override
    public boolean retainAll(Collection<?> collection) {
        this.f_2500094.lock();

        try {
            this.f_0719429 = false;
            return this.f_6151211.retainAll(collection);
        } finally {
            this.f_2500094.unlock();
        }
    }

    @Override
    public void clear() {
        this.f_2500094.lock();

        try {
            this.f_0719429 = false;
            this.f_6151211.clear();
        } finally {
            this.f_2500094.unlock();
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

    public void m_3363095(Predicate<? super T> predicate) {
        this.f_2500094.lock();

        try {
            if (this.f_0719429) {
                throw new IllegalStateException("Concurrent iteration is not supported");
            }

            this.f_0719429 = true;
            ObjectListIterator<T> objectListIterator = this.f_6151211.iterator();

            while (objectListIterator.hasNext()) {
                int i = objectListIterator.nextIndex();
                T object = objectListIterator.next();
                this.f_2500094.unlock();

                boolean bl;
                try {
                    bl = predicate.test(object);
                } finally {
                    this.f_2500094.lock();
                }

                if (this.f_0719429) {
                    if (!bl) {
                        objectListIterator.remove();
                    }
                } else {
                    if (!bl) {
                        if (this.f_6151211.contains(object)) {
                            objectListIterator = this.f_6151211.iterator(object);
                            objectListIterator.next();
                            objectListIterator.remove();
                        } else {
                            f_4426811.warn("Replaying the iteration because the element was removed while iterating " + object);
                            objectListIterator = this.f_6151211.iterator();

                            for (int j = 0; j < i; j++) {
                                objectListIterator.next();
                            }
                        }
                    } else {
                        objectListIterator = this.f_6151211.iterator(object);
                    }

                    this.f_0719429 = true;
                }
            }

            this.f_0719429 = false;
        } finally {
            this.f_2500094.unlock();
        }
    }
}

