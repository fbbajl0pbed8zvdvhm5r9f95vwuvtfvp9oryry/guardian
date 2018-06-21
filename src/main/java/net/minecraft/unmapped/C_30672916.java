package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.reflect.TypeToken;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;
import net.minecraft.util.Utils;
import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.Traversal;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public final class C_30672916 implements C_00455740 {
    private final C_00455740 f_04983818;
    private final C_00455740 f_11980628;

    public C_30672916(C_00455740 c_00455740, C_00455740 c_004557402) {
        this.f_04983818 = c_00455740;
        this.f_11980628 = c_004557402;
    }

    @Override
    public int m_85556432() {
        return Math.max(this.f_04983818.m_85556432(), this.f_11980628.m_85556432());
    }

    @Override
    public C_97844159 m_32019652(final C_97844159 c_97844159) {
        return new C_97844159() {
            @Override
            public C_50967849<?> m_44626138(int i) {
                return C_17592268.m_81643940(
                    C_30672916.this.f_04983818.m_32019652(c_97844159).m_44626138(i), C_30672916.this.f_11980628.m_32019652(c_97844159).m_44626138(i)
                );
            }
        };
    }

    @Override
    public <A, B> C_73660072<A, B> m_03443722(C_73660072<A, B> c_73660072, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return C_97844159.m_46992819(
            i -> this.m_79224223(
                this.f_04983818.m_03443722(c_73660072, c_50967849, c_509678492), this.f_11980628.m_03443722(c_73660072, c_50967849, c_509678492), i
            )
        );
    }

    private <A, B, LS, RS, LT, RT> C_90959896<A, B> m_79224223(C_73660072<A, B> c_73660072, C_73660072<A, B> c_736600722, int i) {
        TypeToken<TraversalP.Mu> typeToken = TraversalP.Mu.f_62211163;
        C_90959896<A, B> c_90959896 = c_73660072.m_76483207(i);
        C_90959896<A, B> c_909598962 = c_736600722.m_76483207(i);
        Optic<? super TraversalP.Mu, ?, ?, A, B> optic = c_90959896.m_81045818()
            .m_37933735(c_90959896.m_06670901(), typeToken)
            .orElseThrow(IllegalArgumentException::new);
        Optic<? super TraversalP.Mu, ?, ?, A, B> optic2 = c_909598962.m_81045818()
            .m_37933735(c_909598962.m_06670901(), typeToken)
            .orElseThrow(IllegalArgumentException::new);
        final Traversal<LS, LT, A, B> traversal = Optics.m_50759866((Optic<? super TraversalP.Mu, LS, LT, A, B>)optic);
        final Traversal<RS, RT, A, B> traversal2 = Optics.m_50759866((Optic<? super TraversalP.Mu, RS, RT, A, B>)optic2);
        return new C_90959896<>(
            ImmutableSet.of(typeToken),
            new Traversal<C_16692459<LS, RS>, C_16692459<LT, RT>, A, B>() {
                @Override
                public <F> C_84040674<C_16692459<LS, RS>, C_79245188<F, C_16692459<LT, RT>>> m_23089869(
                    C_43185448<F, ?> c_43185448, C_84040674<A, C_79245188<F, B>> c_84040674
                ) {
                    return c_16692459 -> c_43185448.m_22460525(
                        C_16692459::m_80240729,
                        (C_79245188<F, F>)traversal.m_23089869(c_43185448, c_84040674).apply(c_16692459.m_91473050()),
                        traversal2.m_23089869(c_43185448, c_84040674).apply(c_16692459.m_43755248())
                    );
                }
            }
        );
    }

    @Override
    public IntFunction<C_14068168<?, ?>> m_75474130(C_97844159 c_97844159, IntFunction<C_14068168<?, ?>> intFunction) {
        return i -> {
            C_14068168<?, ?> c_14068168 = this.f_04983818.m_75474130(c_97844159, intFunction).apply(i);
            C_14068168<?, ?> c_140681682 = this.f_11980628.m_75474130(c_97844159, intFunction).apply(i);
            return this.m_86853547(this.m_32019652(c_97844159).m_44626138(i), c_14068168, c_140681682);
        };
    }

    private <L, R> C_14068168<?, ?> m_86853547(C_50967849<?> c_50967849, C_14068168<L, ?> c_14068168, C_14068168<R, ?> c_140681682) {
        return ((C_30672916.C_48031948)c_50967849).m_67492804(c_14068168, c_140681682);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_30672916)) {
            return false;
        }

        C_30672916 c_30672916 = (C_30672916)object;
        return Objects.equals(this.f_04983818, c_30672916.f_04983818) && Objects.equals(this.f_11980628, c_30672916.f_11980628);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_04983818, this.f_11980628);
    }

    @Override
    public String toString() {
        return "(" + this.f_04983818 + ", " + this.f_11980628 + ")";
    }

    public static final class C_48031948<F, G> extends C_50967849<C_16692459<F, G>> {
        protected final C_50967849<F> f_77003882;
        protected final C_50967849<G> f_44660264;

        public C_48031948(C_50967849<F> c_50967849, C_50967849<G> c_509678492) {
            this.f_77003882 = c_50967849;
            this.f_44660264 = c_509678492;
        }

        @Override
        public C_14068168<C_16692459<F, G>, ?> m_12519100(C_43273078 c_43273078, boolean bl) {
            return this.m_67492804(this.f_77003882.m_20121883(c_43273078), this.f_44660264.m_20121883(c_43273078));
        }

        public <F2, G2> C_14068168<C_16692459<F, G>, ?> m_67492804(C_14068168<F, F2> c_14068168, C_14068168<G, G2> c_140681682) {
            C_14068168<C_16692459<F, G>, C_16692459<F2, G>> c_140681683 = m_05646251(this, this.f_77003882, this.f_44660264, c_14068168);
            C_14068168<C_16692459<F2, G>, C_16692459<F2, G2>> c_140681684 = m_78716806(
                c_140681683.m_17381176().m_55360476(), c_14068168.m_17381176().m_55360476(), this.f_44660264, c_140681682
            );
            return c_140681684.m_99819015(c_140681683);
        }

        private static <F, G, F2> C_14068168<C_16692459<F, G>, C_16692459<F2, G>> m_05646251(
            C_50967849<C_16692459<F, G>> c_50967849, C_50967849<F> c_509678492, C_50967849<G> c_509678493, C_14068168<F, F2> c_14068168
        ) {
            return C_50967849.m_56118038(c_50967849, c_14068168, C_77493202.m_29676535(c_509678492, c_509678493, c_14068168.m_17381176().m_55360476()));
        }

        private static <F, G, G2> C_14068168<C_16692459<F, G>, C_16692459<F, G2>> m_78716806(
            C_50967849<C_16692459<F, G>> c_50967849, C_50967849<F> c_509678492, C_50967849<G> c_509678493, C_14068168<G, G2> c_14068168
        ) {
            return C_50967849.m_56118038(c_50967849, c_14068168, C_77493202.m_98041097(c_509678492, c_509678493, c_14068168.m_17381176().m_55360476()));
        }

        @Override
        public C_00455740 m_13396519() {
            return C_17592268.m_91284186(this.f_77003882.m_67221555(), this.f_44660264.m_67221555());
        }

        @Override
        public Optional<C_57879492.C_86853855<?>> m_16225006(String string, int i) {
            return Utils.m_86228526(this.f_77003882.m_16225006(string, i), () -> this.f_44660264.m_16225006(string, i));
        }

        @Override
        public Optional<C_50967849<?>> m_96797657(int i) {
            return Utils.m_86228526(this.f_77003882.m_96797657(i), () -> this.f_44660264.m_96797657(i));
        }

        @Override
        public <T> C_16692459<T, Optional<C_16692459<F, G>>> m_84768565(C_30519644<T> c_30519644, T object) {
            C_16692459<T, Optional<F>> c_16692459 = this.f_77003882.m_84768565(c_30519644, object);
            if (c_16692459.m_43755248().isPresent()) {
                C_16692459<T, Optional<G>> c_166924592 = this.f_44660264.m_84768565(c_30519644, c_16692459.m_91473050());
                if (c_166924592.m_43755248().isPresent()) {
                    return C_16692459.m_80240729(
                        c_166924592.m_91473050(), Optional.of(C_16692459.m_80240729(c_16692459.m_43755248().get(), c_166924592.m_43755248().get()))
                    );
                }
            }

            return C_16692459.m_80240729(object, Optional.empty());
        }

        public <T> T m_62221106(C_30519644<T> c_30519644, T object, C_16692459<F, G> c_16692459) {
            return this.f_44660264.m_45288681(c_30519644, this.f_77003882.m_45288681(c_30519644, object, c_16692459.m_91473050()), c_16692459.m_43755248());
        }

        @Override
        public String toString() {
            return "(" + this.f_77003882 + ", " + this.f_44660264 + ")";
        }

        @Override
        public boolean m_26727293(Object object, boolean bl) {
            if (!(object instanceof C_30672916.C_48031948)) {
                return false;
            }

            C_30672916.C_48031948<?, ?> c_48031948 = (C_30672916.C_48031948<?, ?>)object;
            return this.f_77003882.m_26727293(c_48031948.f_77003882, bl) && this.f_44660264.m_26727293(c_48031948.f_44660264, bl);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_77003882, this.f_44660264);
        }

        @Override
        public Optional<C_50967849<?>> m_39393719(String string) {
            return Utils.m_86228526(this.f_77003882.m_39393719(string), () -> this.f_44660264.m_39393719(string));
        }

        @Override
        public Optional<C_16692459<F, G>> m_96014641(C_30519644<?> c_30519644) {
            return this.f_77003882
                .m_96014641(c_30519644)
                .flatMap(object -> this.f_44660264.m_96014641(c_30519644).map(object2 -> C_16692459.m_80240729((F)object, (G)object2)));
        }

        @Override
        public <FT, FR> C_24124181<C_77493202<C_16692459<F, G>, ?, FT, FR>, C_50967849.C_15783759> m_64813052(
            C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
        ) {
            C_24124181<C_77493202<F, ?, FT, FR>, C_50967849.C_15783759> c_24124181 = this.f_77003882.m_51044219(c_50967849, c_509678492, c_28423354, bl);
            return c_24124181.m_85412209(this::m_90079358, c_15783759 -> {
                C_24124181<C_77493202<G, ?, FT, FR>, C_50967849.C_15783759> c_24124181x = this.f_44660264.m_51044219(c_50967849, c_509678492, c_28423354, bl);
                return c_24124181x.m_56666845(this::m_62198549);
            });
        }

        private <FT, F2, FR> C_24124181<C_77493202<C_16692459<F, G>, ?, FT, FR>, C_50967849.C_15783759> m_90079358(C_77493202<F, F2, FT, FR> c_77493202) {
            return C_24124181.m_30981803(C_77493202.m_29676535(c_77493202.m_56697986(), this.f_44660264, c_77493202.m_21889140()).m_24769189(c_77493202));
        }

        private <FT, G2, FR> C_77493202<C_16692459<F, G>, ?, FT, FR> m_62198549(C_77493202<G, G2, FT, FR> c_77493202) {
            return C_77493202.m_98041097(this.f_77003882, c_77493202.m_56697986(), c_77493202.m_21889140()).m_24769189(c_77493202);
        }
    }
}

