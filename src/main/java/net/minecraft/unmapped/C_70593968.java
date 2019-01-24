package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Spliterator;
import java.util.Spliterators.AbstractSpliterator;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class C_70593968<T> {
    private final List<T> f_40570967 = Lists.newArrayList();
    private final Spliterator<T> f_39478940;

    public C_70593968(Stream<T> stream) {
        this.f_39478940 = stream.spliterator();
    }

    public Stream<T> m_11038035() {
        return StreamSupport.stream(new AbstractSpliterator<T>(Long.MAX_VALUE, 0) {
            private int f_87523351;

            @Override
            public boolean tryAdvance(Consumer<? super T> consumer) {
                while (this.f_87523351 >= C_70593968.this.f_40570967.size()) {
                    if (!C_70593968.this.f_39478940.tryAdvance(C_70593968.this.f_40570967::add)) {
                        return false;
                    }
                }

                consumer.accept(C_70593968.this.f_40570967.get(this.f_87523351++));
                return true;
            }
        }, false);
    }
}

