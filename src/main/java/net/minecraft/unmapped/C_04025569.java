package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.List;

public interface C_04025569<T> {
    T m_13638923();

    T m_52965510(T object, T object2);

    static <T> C_04025569<List<T>> m_20803159() {
        return new C_04025569<List<T>>() {
            public List<T> m_04360936() {
                return ImmutableList.of();
            }

            public List<T> m_25027066(List<T> list, List<T> list2) {
                Builder<T> builder = ImmutableList.builder();
                builder.addAll(list);
                builder.addAll(list2);
                return builder.build();
            }
        };
    }
}

