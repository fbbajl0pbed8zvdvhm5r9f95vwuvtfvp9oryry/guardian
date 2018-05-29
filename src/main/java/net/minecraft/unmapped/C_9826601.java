package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.List;

public interface C_9826601<T> {
    T m_5519723();

    T m_3183840(T object, T object2);

    static <T> C_9826601<List<T>> m_6362744() {
        return new C_9826601<List<T>>() {
            public List<T> m_5519723() {
                return ImmutableList.of();
            }

            public List<T> m_3183840(List<T> list, List<T> list2) {
                Builder<T> builder = ImmutableList.builder();
                builder.addAll(list);
                builder.addAll(list2);
                return builder.build();
            }
        };
    }
}

