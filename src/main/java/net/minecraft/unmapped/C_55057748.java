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

public final class C_55057748 implements C_00455740 {
    private final C_00455740 f_79765602;
    private final C_00455740 f_66149453;

    public C_55057748(C_00455740 c_00455740, C_00455740 c_004557402) {
        this.f_79765602 = c_00455740;
        this.f_66149453 = c_004557402;
    }

    @Override
    public int m_85556432() {
        return Math.max(this.f_79765602.m_85556432(), this.f_66149453.m_85556432());
    }

    @Override
    public C_97844159 m_32019652(final C_97844159 c_97844159) {
        return new C_97844159() {
            @Override
            public C_50967849<?> m_44626138(int i) {
                return C_17592268.m_06571352(
                    C_55057748.this.f_79765602.m_32019652(c_97844159).m_44626138(i), C_55057748.this.f_66149453.m_32019652(c_97844159).m_44626138(i)
                );
            }
        };
    }

    @Override
    public <A, B> C_73660072<A, B> m_03443722(C_73660072<A, B> c_73660072, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return C_97844159.m_46992819(
            i -> this.m_33504188(
                this.f_79765602.m_03443722(c_73660072, c_50967849, c_509678492), this.f_66149453.m_03443722(c_73660072, c_50967849, c_509678492), i
            )
        );
    }

    private <A, B, LS, RS, LT, RT> C_90959896<A, B> m_33504188(final C_73660072<A, B> c_73660072, final C_73660072<A, B> c_736600722, final int i) {
        final TypeToken<TraversalP.Mu> typeToken = TraversalP.Mu.f_62211163;
        return new C_90959896<>(
            ImmutableSet.of(typeToken),
            new Traversal<C_24124181<LS, RS>, C_24124181<LT, RT>, A, B>() {
                @Override
                public <F> C_84040674<C_24124181<LS, RS>, C_79245188<F, C_24124181<LT, RT>>> m_23089869(
                    C_43185448<F, ?> c_43185448, C_84040674<A, C_79245188<F, B>> c_84040674
                ) {
                    return c_24124181 -> c_24124181.m_85412209(
                        object -> {
                            C_90959896<A, B> c_90959896 = c_73660072.m_76483207(i);
                            Traversal<LS, LT, A, B> traversal = Optics.m_50759866(
                                (Optic<? super TraversalP.Mu, LS, LT, A, B>)c_90959896.m_81045818()
                                    .m_37933735(c_90959896.m_06670901(), typeToken)
                                    .orElseThrow(IllegalArgumentException::new)
                            );
                            return c_43185448.m_41991299(C_24124181::m_30981803, traversal.m_23089869(c_43185448, c_84040674).apply((LS)object));
                        },
                        object -> {
                            C_90959896<A, B> c_90959896 = c_736600722.m_76483207(i);
                            Traversal<RS, RT, A, B> traversal = Optics.m_50759866(
                                (Optic<? super TraversalP.Mu, RS, RT, A, B>)c_90959896.m_81045818()
                                    .m_37933735(c_90959896.m_06670901(), typeToken)
                                    .orElseThrow(IllegalArgumentException::new)
                            );
                            return c_43185448.m_41991299(C_24124181::m_35805582, traversal.m_23089869(c_43185448, c_84040674).apply((RS)object));
                        }
                    );
                }
            }
        );
    }

    @Override
    public IntFunction<C_14068168<?, ?>> m_75474130(C_97844159 c_97844159, IntFunction<C_14068168<?, ?>> intFunction) {
        return i -> {
            C_14068168<?, ?> c_14068168 = this.f_79765602.m_75474130(c_97844159, intFunction).apply(i);
            C_14068168<?, ?> c_140681682 = this.f_66149453.m_75474130(c_97844159, intFunction).apply(i);
            return this.m_32710096(this.m_32019652(c_97844159).m_44626138(i), c_14068168, c_140681682);
        };
    }

    private <L, R> C_14068168<?, ?> m_32710096(C_50967849<?> c_50967849, C_14068168<L, ?> c_14068168, C_14068168<R, ?> c_140681682) {
        return ((C_55057748.C_14755458)c_50967849).m_22995544(c_14068168, c_140681682);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_55057748)) {
            return false;
        }

        C_55057748 c_55057748 = (C_55057748)object;
        return Objects.equals(this.f_79765602, c_55057748.f_79765602) && Objects.equals(this.f_66149453, c_55057748.f_66149453);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_79765602, this.f_66149453);
    }

    @Override
    public String toString() {
        return "(" + this.f_79765602 + " | " + this.f_66149453 + ")";
    }

    public static final class C_14755458<F, G> extends C_50967849<C_24124181<F, G>> {
        protected final C_50967849<F> f_27619867;
        protected final C_50967849<G> f_29757138;

        public C_14755458(C_50967849<F> c_50967849, C_50967849<G> c_509678492) {
            this.f_27619867 = c_50967849;
            this.f_29757138 = c_509678492;
        }

        @Override
        public C_14068168<C_24124181<F, G>, ?> m_12519100(C_43273078 c_43273078, boolean bl) {
            return this.m_22995544(this.f_27619867.m_20121883(c_43273078), this.f_29757138.m_20121883(c_43273078));
        }

        public <F2, G2> C_14068168<C_24124181<F, G>, ?> m_22995544(C_14068168<F, F2> c_14068168, C_14068168<G, G2> c_140681682) {
            C_14068168<C_24124181<F, G>, C_24124181<F2, G>> c_140681683 = m_73251826(this, this.f_27619867, this.f_29757138, c_14068168);
            C_14068168<C_24124181<F2, G>, C_24124181<F2, G2>> c_140681684 = m_99782239(
                c_140681683.m_17381176().m_55360476(), c_14068168.m_17381176().m_55360476(), this.f_29757138, c_140681682
            );
            return c_140681684.m_99819015(c_140681683);
        }

        private static <F, G, F2> C_14068168<C_24124181<F, G>, C_24124181<F2, G>> m_73251826(
            C_50967849<C_24124181<F, G>> c_50967849, C_50967849<F> c_509678492, C_50967849<G> c_509678493, C_14068168<F, F2> c_14068168
        ) {
            return C_50967849.m_56118038(c_50967849, c_14068168, C_77493202.m_20452654(c_509678492, c_509678493, c_14068168.m_17381176().m_55360476()));
        }

        private static <F, G, G2> C_14068168<C_24124181<F, G>, C_24124181<F, G2>> m_99782239(
            C_50967849<C_24124181<F, G>> c_50967849, C_50967849<F> c_509678492, C_50967849<G> c_509678493, C_14068168<G, G2> c_14068168
        ) {
            return C_50967849.m_56118038(c_50967849, c_14068168, C_77493202.m_41668684(c_509678492, c_509678493, c_14068168.m_17381176().m_55360476()));
        }

        @Override
        public C_00455740 m_13396519() {
            return C_17592268.m_88431945(this.f_27619867.m_67221555(), this.f_29757138.m_67221555());
        }

        @Override
        public Optional<C_57879492.C_86853855<?>> m_16225006(String string, int i) {
            return Utils.m_86228526(this.f_27619867.m_16225006(string, i), () -> this.f_29757138.m_16225006(string, i));
        }

        @Override
        public Optional<C_50967849<?>> m_96797657(int i) {
            return Utils.m_86228526(this.f_27619867.m_96797657(i), () -> this.f_29757138.m_96797657(i));
        }

        @Override
        public <T> C_16692459<T, Optional<C_24124181<F, G>>> m_84768565(C_30519644<T> c_30519644, T object) {
            C_16692459<T, Optional<C_24124181<F, G>>> c_16692459 = this.f_27619867
                .m_84768565(c_30519644, object)
                .m_12029887(optional -> optional.map(C_24124181::m_30981803));
            return c_16692459.m_43755248().isPresent()
                ? c_16692459
                : this.f_29757138.m_84768565(c_30519644, object).m_12029887(optional -> optional.map(C_24124181::m_35805582));
        }

        public <T> T m_41801040(C_30519644<T> c_30519644, T object, C_24124181<F, G> c_24124181) {
            return c_24124181.m_85412209(
                object2 -> this.f_27619867.m_45288681(c_30519644, object, (F)object2), object2 -> this.f_29757138.m_45288681(c_30519644, object, (G)object2)
            );
        }

        @Override
        public String toString() {
            return "(" + this.f_27619867 + " | " + this.f_29757138 + ")";
        }

        @Override
        public boolean m_26727293(Object object, boolean bl) {
            if (!(object instanceof C_55057748.C_14755458)) {
                return false;
            }

            C_55057748.C_14755458<?, ?> c_14755458 = (C_55057748.C_14755458<?, ?>)object;
            return this.f_27619867.m_26727293(c_14755458.f_27619867, bl) && this.f_29757138.m_26727293(c_14755458.f_29757138, bl);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_27619867, this.f_29757138);
        }

        @Override
        public Optional<C_50967849<?>> m_39393719(String string) {
            return Utils.m_86228526(this.f_27619867.m_39393719(string), () -> this.f_29757138.m_39393719(string));
        }

        @Override
        public Optional<C_24124181<F, G>> m_96014641(C_30519644<?> c_30519644) {
            return Utils.m_86228526(
                this.f_29757138.m_96014641(c_30519644).map(C_24124181::m_35805582), () -> this.f_27619867.m_96014641(c_30519644).map(C_24124181::m_30981803)
            );
        }

        private static <A, B, LS, RS, LT, RT> C_77493202<C_24124181<LS, RS>, C_24124181<LT, RT>, A, B> m_60632377(
            final C_77493202<LS, LT, A, B> c_77493202, final C_77493202<RS, RT, A, B> c_774932022
        ) {
            final TypeToken<TraversalP.Mu> typeToken = TraversalP.Mu.f_62211163;
            return new C_77493202<>(
                typeToken,
                C_17592268.m_06571352(c_77493202.m_56697986(), c_774932022.m_56697986()),
                C_17592268.m_06571352(c_77493202.m_21889140(), c_774932022.m_21889140()),
                c_77493202.m_15019532(),
                c_77493202.m_51780637(),
                new Traversal<C_24124181<LS, RS>, C_24124181<LT, RT>, A, B>() {
                    @Override
                    public <F> C_84040674<C_24124181<LS, RS>, C_79245188<F, C_24124181<LT, RT>>> m_23089869(
                        C_43185448<F, ?> c_43185448, C_84040674<A, C_79245188<F, B>> c_84040674
                    ) {
                        return c_24124181 -> c_24124181.m_85412209(
                            object -> {
                                Traversal<LS, LT, A, B> traversal = Optics.m_50759866(
                                    c_77493202.m_36577497().m_37933735(c_77493202.m_68525226(), typeToken).orElseThrow(IllegalArgumentException::new)
                                );
                                return c_43185448.m_41991299(C_24124181::m_30981803, traversal.m_23089869(c_43185448, c_84040674).apply((LS)object));
                            },
                            object -> {
                                Traversal<RS, RT, A, B> traversal = Optics.m_50759866(
                                    c_774932022.m_36577497().m_37933735(c_774932022.m_68525226(), typeToken).orElseThrow(IllegalArgumentException::new)
                                );
                                return c_43185448.m_41991299(C_24124181::m_35805582, traversal.m_23089869(c_43185448, c_84040674).apply((RS)object));
                            }
                        );
                    }
                }
            );
        }

        @Override
        public <FT, FR> C_24124181<C_77493202<C_24124181<F, G>, ?, FT, FR>, C_50967849.C_15783759> m_64813052(
            C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
        ) {
            C_24124181<C_77493202<F, ?, FT, FR>, C_50967849.C_15783759> c_24124181 = this.f_27619867.m_51044219(c_50967849, c_509678492, c_28423354, bl);
            C_24124181<C_77493202<G, ?, FT, FR>, C_50967849.C_15783759> c_241241812 = this.f_29757138.m_51044219(c_50967849, c_509678492, c_28423354, bl);
            if (c_24124181.m_41650156().isPresent() && c_241241812.m_41650156().isPresent()) {
                return C_24124181.m_30981803(m_60632377(c_24124181.m_41650156().get(), c_241241812.m_41650156().get()));
            } else {
                return c_24124181.m_41650156().isPresent() ? c_24124181.m_56666845(this::m_83163389) : c_241241812.m_56666845(this::m_54425915);
            }
        }

        private <FT, FR, F2> C_77493202<C_24124181<F, G>, ?, FT, FR> m_83163389(C_77493202<F, F2, FT, FR> c_77493202) {
            return C_77493202.m_20452654(c_77493202.m_56697986(), this.f_29757138, c_77493202.m_21889140()).m_24769189(c_77493202);
        }

        private <FT, FR, G2> C_77493202<C_24124181<F, G>, ?, FT, FR> m_54425915(C_77493202<G, G2, FT, FR> c_77493202) {
            return C_77493202.m_41668684(this.f_27619867, c_77493202.m_56697986(), c_77493202.m_21889140()).m_24769189(c_77493202);
        }
    }
}

