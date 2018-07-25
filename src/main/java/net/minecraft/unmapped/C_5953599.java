package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterators.AbstractSpliterator;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class C_5953599<T> {
    private final List<T> f_8448850 = Lists.newArrayList();
    private final Iterator<T> f_5931757;

    public C_5953599(Stream<T> stream) {
        this.f_5931757 = stream.iterator();
    }

    public Stream<T> m_6651471() {
        return StreamSupport.stream(new AbstractSpliterator<T>(Long.MAX_VALUE, 0) {
            private int f_4130185 = 0;

            @Override
            public boolean tryAdvance(Consumer<? super T> consumer) {
                T object;
                if (this.f_4130185 >= C_5953599.this.f_8448850.size()) {
                    if (!C_5953599.this.f_5931757.hasNext()) {
                        return false;
                    }

                    object = C_5953599.this.f_5931757.next();
                    C_5953599.this.f_8448850.add(object);
                } else {
                    object = C_5953599.this.f_8448850.get(this.f_4130185);
                }

                this.f_4130185++;
                consumer.accept(object);
                return true;
            }
        }, false);
    }
}

