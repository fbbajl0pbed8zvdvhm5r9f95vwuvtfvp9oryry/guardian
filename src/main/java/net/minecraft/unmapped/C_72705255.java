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

public final class C_72705255 implements C_00455740 {
    private final C_00455740 f_40601426;
    private final C_00455740 f_09194933;

    public C_72705255(C_00455740 c_00455740, C_00455740 c_004557402) {
        this.f_40601426 = c_00455740;
        this.f_09194933 = c_004557402;
    }

    @Override
    public int m_85556432() {
        return Math.max(this.f_40601426.m_85556432(), this.f_09194933.m_85556432());
    }

    @Override
    public C_97844159 m_32019652(final C_97844159 c_97844159) {
        return new C_97844159() {
            @Override
            public C_50967849<?> m_44626138(int i) {
                return C_17592268.m_48117320(
                    C_72705255.this.f_40601426.m_32019652(c_97844159).m_44626138(i), C_72705255.this.f_09194933.m_32019652(c_97844159).m_44626138(i)
                );
            }
        };
    }

    @Override
    public <A, B> C_73660072<A, B> m_03443722(C_73660072<A, B> c_73660072, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return C_97844159.m_46992819(i -> {
            C_90959896<A, B> c_90959896 = this.f_09194933.m_03443722(c_73660072, c_50967849, c_509678492).m_76483207(i);
            Set set = Sets.newHashSet(c_90959896.m_06670901());
            set.add(TraversalP.Mu.f_62211163);
            return new C_90959896<>(set, this.m_86707712(c_90959896.m_81045818()));
        });
    }

    private <S, T, A, B> Optic<?, ?, ?, A, B> m_86707712(Optic<?, S, T, A, B> optic) {
        return new ListTraversal<C_16692459<F, G>, C_16692459<F, G2>>().m_58568926(Optics.m_86062014()).m_22645825(optic);
    }

    @Override
    public IntFunction<C_14068168<?, ?>> m_75474130(C_97844159 c_97844159, IntFunction<C_14068168<?, ?>> intFunction) {
        return i -> {
            C_14068168<?, ?> c_14068168 = this.f_40601426.m_75474130(c_97844159, intFunction).apply(i);
            C_14068168<?, ?> c_140681682 = this.f_09194933.m_75474130(c_97844159, intFunction).apply(i);
            return this.m_90674578(this.m_32019652(c_97844159).m_44626138(i), c_14068168, c_140681682);
        };
    }

    private <L, R> C_14068168<?, ?> m_90674578(C_50967849<?> c_50967849, C_14068168<L, ?> c_14068168, C_14068168<R, ?> c_140681682) {
        return ((C_72705255.C_67469142)c_50967849).m_15815669(c_14068168, c_140681682);
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof C_72705255 && Objects.equals(this.f_09194933, ((C_72705255)object).f_09194933);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_09194933);
    }

    @Override
    public String toString() {
        return "CompoundList[" + this.f_09194933 + "]";
    }

    public static final class C_67469142<K, V> extends C_50967849<List<C_16692459<K, V>>> {
        protected final C_50967849<K> f_22666024;
        protected final C_50967849<V> f_67309827;

        public C_67469142(C_50967849<K> c_50967849, C_50967849<V> c_509678492) {
            this.f_22666024 = c_50967849;
            this.f_67309827 = c_509678492;
        }

        @Override
        public C_14068168<List<C_16692459<K, V>>, ?> m_12519100(C_43273078 c_43273078, boolean bl) {
            return this.m_15815669(this.f_22666024.m_20121883(c_43273078), this.f_67309827.m_20121883(c_43273078));
        }

        public <K2, V2> C_14068168<List<C_16692459<K, V>>, ?> m_15815669(C_14068168<K, K2> c_14068168, C_14068168<V, V2> c_140681682) {
            C_14068168<List<C_16692459<K, V>>, List<C_16692459<K2, V>>> c_140681683 = m_90891090(this, this.f_22666024, this.f_67309827, c_14068168);
            C_14068168<List<C_16692459<K2, V>>, List<C_16692459<K2, V2>>> c_140681684 = m_64119804(
                c_140681683.m_17381176().m_55360476(), c_14068168.m_17381176().m_55360476(), this.f_67309827, c_140681682
            );
            return c_140681684.m_99819015(c_140681683);
        }

        private static <K, V, K2> C_14068168<List<C_16692459<K, V>>, List<C_16692459<K2, V>>> m_90891090(
            C_50967849<List<C_16692459<K, V>>> c_50967849, C_50967849<K> c_509678492, C_50967849<V> c_509678493, C_14068168<K, K2> c_14068168
        ) {
            return C_50967849.m_56118038(c_50967849, c_14068168, C_77493202.m_02744166(c_509678492, c_14068168.m_17381176().m_55360476(), c_509678493));
        }

        private static <K, V, V2> C_14068168<List<C_16692459<K, V>>, List<C_16692459<K, V2>>> m_64119804(
            C_50967849<List<C_16692459<K, V>>> c_50967849, C_50967849<K> c_509678492, C_50967849<V> c_509678493, C_14068168<V, V2> c_14068168
        ) {
            return C_50967849.m_56118038(c_50967849, c_14068168, C_77493202.m_90092634(c_509678492, c_509678493, c_14068168.m_17381176().m_55360476()));
        }

        @Override
        public C_00455740 m_13396519() {
            return new C_72705255(this.f_22666024.m_67221555(), this.f_67309827.m_67221555());
        }

        @Override
        public Optional<List<C_16692459<K, V>>> m_96014641(C_30519644<?> c_30519644) {
            return Optional.of(ImmutableList.of());
        }

        @Override
        public <FT, FR> C_24124181<C_77493202<List<C_16692459<K, V>>, ?, FT, FR>, C_50967849.C_15783759> m_64813052(
            C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
        ) {
            C_24124181<C_77493202<K, ?, FT, FR>, C_50967849.C_15783759> c_24124181 = this.f_22666024.m_51044219(c_50967849, c_509678492, c_28423354, bl);
            return c_24124181.m_85412209(this::m_65160630, c_15783759 -> {
                C_24124181<C_77493202<V, ?, FT, FR>, C_50967849.C_15783759> c_24124181x = this.f_67309827.m_51044219(c_50967849, c_509678492, c_28423354, bl);
                return c_24124181x.m_56666845(this::m_31639707);
            });
        }

        private <FT, K2, FR> C_24124181<C_77493202<List<C_16692459<K, V>>, ?, FT, FR>, C_50967849.C_15783759> m_65160630(C_77493202<K, K2, FT, FR> c_77493202) {
            return C_24124181.m_30981803(C_77493202.m_02744166(c_77493202.m_56697986(), c_77493202.m_21889140(), this.f_67309827).m_24769189(c_77493202));
        }

        private <FT, V2, FR> C_77493202<List<C_16692459<K, V>>, ?, FT, FR> m_31639707(C_77493202<V, V2, FT, FR> c_77493202) {
            return C_77493202.m_90092634(this.f_22666024, c_77493202.m_56697986(), c_77493202.m_21889140()).m_24769189(c_77493202);
        }

        @Override
        public <T> C_16692459<T, Optional<List<C_16692459<K, V>>>> m_84768565(C_30519644<T> c_30519644, T object) {
            return c_30519644.m_39398547(object).map(map -> {
                com.google.common.collect.ImmutableList.Builder<C_16692459<K, V>> builder = ImmutableList.builder();
                Builder<T, T> builder2 = ImmutableMap.builder();

                for (Entry<T, T> entry : map.entrySet()) {
                    C_16692459<T, Optional<K>> c_16692459 = this.f_22666024.m_84768565(c_30519644, entry.getKey());
                    C_16692459<T, Optional<V>> c_166924592 = this.f_67309827.m_84768565(c_30519644, entry.getValue());
                    if (c_16692459.m_43755248().isPresent() && c_166924592.m_43755248().isPresent()) {
                        builder.add(C_16692459.m_80240729(c_16692459.m_43755248().get(), c_166924592.m_43755248().get()));
                    } else {
                        builder2.put(entry);
                    }
                }

                return C_16692459.m_80240729(c_30519644.m_82865882(builder2.build()), Optional.of(builder.build()));
            }).orElseGet(() -> C_16692459.m_80240729(object, Optional.empty()));
        }

        public <T> T m_94818238(C_30519644<T> c_30519644, T object, List<C_16692459<K, V>> list) {
            Builder<T, T> builder = ImmutableMap.builder();
            list.forEach(
                c_16692459 -> builder.put(
                    this.f_22666024.m_45288681(c_30519644, c_30519644.m_91957396(), c_16692459.m_91473050()),
                    this.f_67309827.m_45288681(c_30519644, c_30519644.m_91957396(), c_16692459.m_43755248())
                )
            );
            return c_30519644.m_34905734(c_30519644.m_82865882(builder.build()), object);
        }

        @Override
        public String toString() {
            return "CompoundList[" + this.f_22666024 + " -> " + this.f_67309827 + "]";
        }

        @Override
        public boolean m_26727293(Object object, boolean bl) {
            if (!(object instanceof C_72705255.C_67469142)) {
                return false;
            }

            C_72705255.C_67469142<?, ?> c_67469142 = (C_72705255.C_67469142<?, ?>)object;
            return this.f_22666024.m_26727293(c_67469142.f_22666024, bl) && this.f_67309827.m_26727293(c_67469142.f_67309827, bl);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_22666024, this.f_67309827);
        }
    }
}

