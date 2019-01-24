package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Spliterator;
import java.util.Spliterators.AbstractSpliterator;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class C_5953599<T> {
    private final List<T> f_8448850 = Lists.newArrayList();
    private final Spliterator<T> f_5931757;

    public C_5953599(Stream<T> stream) {
        this.f_5931757 = stream.spliterator();
    }

    public Stream<T> m_6651471() {
        return StreamSupport.stream(new AbstractSpliterator<T>(Long.MAX_VALUE, 0) {
            private int f_4130185;

            @Override
            public boolean tryAdvance(Consumer<? super T> consumer) {
                while (this.f_4130185 >= C_5953599.this.f_8448850.size()) {
                    if (!C_5953599.this.f_5931757.tryAdvance(C_5953599.this.f_8448850::add)) {
                        return false;
                    }
                }

                consumer.accept(C_5953599.this.f_8448850.get(this.f_4130185++));
                return true;
            }
        }, false);
    }
}

