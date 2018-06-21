package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.IntFunction;
import net.minecraft.util.datafix.optics.ListTraversal;
import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public final class C_4323779 implements C_4932706 {
    private final C_4932706 f_6223123;
    private final C_4932706 f_4444861;

    public C_4323779(C_4932706 c_4932706, C_4932706 c_49327062) {
        this.f_6223123 = c_4932706;
        this.f_4444861 = c_49327062;
    }

    @Override
    public int m_8476351() {
        return Math.max(this.f_6223123.m_8476351(), this.f_4444861.m_8476351());
    }

    @Override
    public C_5898693 m_7227092(final C_5898693 c_5898693) {
        return new C_5898693() {
            @Override
            public C_9475358<?> apply(int i) {
                return C_3580359.m_3404371(C_4323779.this.f_6223123.m_7227092(c_5898693).apply(i), C_4323779.this.f_4444861.m_7227092(c_5898693).apply(i));
            }
        };
    }

    @Override
    public <A, B> C_4820199<A, B> m_8351830(C_4820199<A, B> c_4820199, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return C_5898693.familyOptic(i -> {
            C_5812354<A, B> c_5812354 = this.f_4444861.m_8351830(c_4820199, c_9475358, c_94753582).apply(i);
            Set set = Sets.newHashSet(c_5812354.m_2788362());
            set.add(TraversalP.Mu.f_4082553);
            return new C_5812354<>(set, this.m_8278838(c_5812354.m_8946935()));
        });
    }

    private <S, T, A, B> Optic<?, ?, ?, A, B> m_8278838(Optic<?, S, T, A, B> optic) {
        return new ListTraversal<C_3327223<F, G>, C_3327223<F, G2>>().m_8115087(Optics.m_8615093()).m_1898193(optic);
    }

    @Override
    public IntFunction<C_6024409<?, ?>> m_4562459(C_5898693 c_5898693, IntFunction<C_6024409<?, ?>> intFunction) {
        return i -> {
            C_6024409<?, ?> c_6024409 = this.f_6223123.m_4562459(c_5898693, intFunction).apply(i);
            C_6024409<?, ?> c_60244092 = this.f_4444861.m_4562459(c_5898693, intFunction).apply(i);
            return this.m_0139042(this.m_7227092(c_5898693).apply(i), c_6024409, c_60244092);
        };
    }

    private <L, R> C_6024409<?, ?> m_0139042(C_9475358<?> c_9475358, C_6024409<L, ?> c_6024409, C_6024409<R, ?> c_60244092) {
        return ((C_4323779.C_0384850)c_9475358).m_0771089(c_6024409, c_60244092);
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof C_4323779 && Objects.equals(this.f_4444861, ((C_4323779)object).f_4444861);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_4444861);
    }

    @Override
    public String toString() {
        return "CompoundList[" + this.f_4444861 + "]";
    }

    public static final class C_0384850<K, V> extends C_9475358<List<C_3327223<K, V>>> {
        protected final C_9475358<K> f_4195856;
        protected final C_9475358<V> f_1884279;

        public C_0384850(C_9475358<K> c_9475358, C_9475358<V> c_94753582) {
            this.f_4195856 = c_9475358;
            this.f_1884279 = c_94753582;
        }

        @Override
        public C_6024409<List<C_3327223<K, V>>, ?> m_7956469(C_6383824 c_6383824, boolean bl) {
            return this.m_0771089(this.f_4195856.m_7075892(c_6383824), this.f_1884279.m_7075892(c_6383824));
        }

        public <K2, V2> C_6024409<List<C_3327223<K, V>>, ?> m_0771089(C_6024409<K, K2> c_6024409, C_6024409<V, V2> c_60244092) {
            C_6024409<List<C_3327223<K, V>>, List<C_3327223<K2, V>>> c_60244093 = m_8834856(this, this.f_4195856, this.f_1884279, c_6024409);
            C_6024409<List<C_3327223<K2, V>>, List<C_3327223<K2, V2>>> c_60244094 = m_2965057(
                c_60244093.m_3758623().m_5158306(), c_6024409.m_3758623().m_5158306(), this.f_1884279, c_60244092
            );
            return c_60244094.m_2705785(c_60244093);
        }

        private static <K, V, K2> C_6024409<List<C_3327223<K, V>>, List<C_3327223<K2, V>>> m_8834856(
            C_9475358<List<C_3327223<K, V>>> c_9475358, C_9475358<K> c_94753582, C_9475358<V> c_94753583, C_6024409<K, K2> c_6024409
        ) {
            return C_9475358.m_7047252(c_9475358, c_6024409, C_5119210.m_1474511(c_94753582, c_6024409.m_3758623().m_5158306(), c_94753583));
        }

        private static <K, V, V2> C_6024409<List<C_3327223<K, V>>, List<C_3327223<K, V2>>> m_2965057(
            C_9475358<List<C_3327223<K, V>>> c_9475358, C_9475358<K> c_94753582, C_9475358<V> c_94753583, C_6024409<V, V2> c_6024409
        ) {
            return C_9475358.m_7047252(c_9475358, c_6024409, C_5119210.m_7589565(c_94753582, c_94753583, c_6024409.m_3758623().m_5158306()));
        }

        @Override
        public C_4932706 m_3750427() {
            return new C_4323779(this.f_4195856.m_0749758(), this.f_1884279.m_0749758());
        }

        @Override
        public Optional<List<C_3327223<K, V>>> m_3233261(C_8785082<?> c_8785082) {
            return Optional.of(ImmutableList.of());
        }

        @Override
        public <FT, FR> C_6158535<C_5119210<List<C_3327223<K, V>>, ?, FT, FR>, C_9475358.C_6975227> m_3731442(
            C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
        ) {
            C_6158535<C_5119210<K, ?, FT, FR>, C_9475358.C_6975227> c_6158535 = this.f_4195856.m_2851062(c_9475358, c_94753582, c_4257505, bl);
            return c_6158535.m_5023407(this::m_1099838, c_6975227 -> {
                C_6158535<C_5119210<V, ?, FT, FR>, C_9475358.C_6975227> c_6158535x = this.f_1884279.m_2851062(c_9475358, c_94753582, c_4257505, bl);
                return c_6158535x.m_4062417(this::m_1484083);
            });
        }

        private <FT, K2, FR> C_6158535<C_5119210<List<C_3327223<K, V>>, ?, FT, FR>, C_9475358.C_6975227> m_1099838(C_5119210<K, K2, FT, FR> c_5119210) {
            return C_6158535.m_2008699(C_5119210.m_1474511(c_5119210.m_7823528(), c_5119210.m_4240683(), this.f_1884279).m_9597593(c_5119210));
        }

        private <FT, V2, FR> C_5119210<List<C_3327223<K, V>>, ?, FT, FR> m_1484083(C_5119210<V, V2, FT, FR> c_5119210) {
            return C_5119210.m_7589565(this.f_4195856, c_5119210.m_7823528(), c_5119210.m_4240683()).m_9597593(c_5119210);
        }

        @Override
        public <T> C_3327223<T, Optional<List<C_3327223<K, V>>>> m_8207017(C_8785082<T> c_8785082, T object) {
            return c_8785082.m_6858287(object).map(map -> {
                com.google.common.collect.ImmutableList.Builder<C_3327223<K, V>> builder = ImmutableList.builder();
                Builder<T, T> builder2 = ImmutableMap.builder();

                for (Entry<T, T> entry : map.entrySet()) {
                    C_3327223<T, Optional<K>> c_3327223 = this.f_4195856.m_8207017(c_8785082, entry.getKey());
                    C_3327223<T, Optional<V>> c_33272232 = this.f_1884279.m_8207017(c_8785082, entry.getValue());
                    if (c_3327223.m_2074969().isPresent() && c_33272232.m_2074969().isPresent()) {
                        builder.add(C_3327223.m_4516495(c_3327223.m_2074969().get(), c_33272232.m_2074969().get()));
                    } else {
                        builder2.put(entry);
                    }
                }

                return C_3327223.m_4516495(c_8785082.m_5749116(builder2.build()), Optional.of(builder.build()));
            }).orElseGet(() -> C_3327223.m_4516495(object, Optional.empty()));
        }

        public <T> T m_7349089(C_8785082<T> c_8785082, T object, List<C_3327223<K, V>> list) {
            Builder<T, T> builder = ImmutableMap.builder();
            list.forEach(
                c_3327223 -> builder.put(
                    this.f_4195856.m_7349089(c_8785082, c_8785082.m_9182428(), c_3327223.m_1278000()),
                    this.f_1884279.m_7349089(c_8785082, c_8785082.m_9182428(), c_3327223.m_2074969())
                )
            );
            return c_8785082.m_9153651(c_8785082.m_5749116(builder.build()), object);
        }

        @Override
        public String toString() {
            return "CompoundList[" + this.f_4195856 + " -> " + this.f_1884279 + "]";
        }

        @Override
        public boolean m_4705506(Object object, boolean bl) {
            if (!(object instanceof C_4323779.C_0384850)) {
                return false;
            }

            C_4323779.C_0384850<?, ?> c_0384850 = (C_4323779.C_0384850<?, ?>)object;
            return this.f_4195856.m_4705506(c_0384850.f_4195856, bl) && this.f_1884279.m_4705506(c_0384850.f_1884279, bl);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_4195856, this.f_1884279);
        }
    }
}

