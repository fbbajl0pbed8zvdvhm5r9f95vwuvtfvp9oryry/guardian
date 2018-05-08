package net.minecraft.util.datafix.optics;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.List;
import net.minecraft.unmapped.C_43185448;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;

public final class ListTraversal<A, B> implements Traversal<List<A>, List<B>, A, B> {
    @Override
    public <F> C_84040674<List<A>, C_79245188<F, List<B>>> m_23089869(C_43185448<F, ?> c_43185448, C_84040674<A, C_79245188<F, B>> c_84040674) {
        return list -> {
            C_79245188<F, List<B>> c_79245188 = c_43185448.m_51558230(ImmutableList.of());

            for (A object : list) {
                c_79245188 = c_43185448.m_22460525((listx, objectx) -> {
                    Builder<B> builder = ImmutableList.builder();
                    builder.addAll(listx);
                    builder.add((B)objectx);
                    return builder.build();
                }, c_79245188, c_84040674.apply(object));
            }

            return c_79245188;
        };
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof ListTraversal;
    }

    @Override
    public String toString() {
        return "ListTraversal";
    }
}

