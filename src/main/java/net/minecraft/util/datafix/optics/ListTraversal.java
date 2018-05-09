package net.minecraft.util.datafix.optics;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.List;
import net.minecraft.unmapped.C_5045468;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;

public final class ListTraversal<A, B> implements Traversal<List<A>, List<B>, A, B> {
    @Override
    public <F> C_7644056<List<A>, C_5938125<F, List<B>>> m_8712408(C_5045468<F, ?> c_5045468, C_7644056<A, C_5938125<F, B>> c_7644056) {
        return list -> {
            C_5938125<F, List<B>> c_5938125 = c_5045468.m_4686877(ImmutableList.of());

            for (A object : list) {
                c_5938125 = c_5045468.m_2312658((listx, objectx) -> {
                    Builder<B> builder = ImmutableList.builder();
                    builder.addAll(listx);
                    builder.add((B)objectx);
                    return builder.build();
                }, c_5938125, c_7644056.apply(object));
            }

            return c_5938125;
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

