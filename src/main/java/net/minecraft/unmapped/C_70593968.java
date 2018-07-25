package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterators.AbstractSpliterator;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class C_70593968<T> {
    private final List<T> f_40570967 = Lists.newArrayList();
    private final Iterator<T> f_39478940;

    public C_70593968(Stream<T> stream) {
        this.f_39478940 = stream.iterator();
    }

    public Stream<T> m_11038035() {
        return StreamSupport.stream(new AbstractSpliterator<T>(Long.MAX_VALUE, 0) {
            private int f_87523351 = 0;

            @Override
            public boolean tryAdvance(Consumer<? super T> consumer) {
                T object;
                if (this.f_87523351 >= C_70593968.this.f_40570967.size()) {
                    if (!C_70593968.this.f_39478940.hasNext()) {
                        return false;
                    }

                    object = C_70593968.this.f_39478940.next();
                    C_70593968.this.f_40570967.add(object);
                } else {
                    object = C_70593968.this.f_40570967.get(this.f_87523351);
                }

                this.f_87523351++;
                consumer.accept(object);
                return true;
            }
        }, false);
    }
}

