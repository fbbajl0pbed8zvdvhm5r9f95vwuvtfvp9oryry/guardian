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

public final class C_0958966 implements C_4932706 {
    private final C_4932706 f_2989846;
    private final C_4932706 f_4960880;

    public C_0958966(C_4932706 c_4932706, C_4932706 c_49327062) {
        this.f_2989846 = c_4932706;
        this.f_4960880 = c_49327062;
    }

    @Override
    public int m_8476351() {
        return Math.max(this.f_2989846.m_8476351(), this.f_4960880.m_8476351());
    }

    @Override
    public C_5898693 m_7227092(final C_5898693 c_5898693) {
        return new C_5898693() {
            @Override
            public C_9475358<?> apply(int i) {
                return C_3580359.m_4619582(C_0958966.this.f_2989846.m_7227092(c_5898693).apply(i), C_0958966.this.f_4960880.m_7227092(c_5898693).apply(i));
            }
        };
    }

    @Override
    public <A, B> C_4820199<A, B> m_8351830(C_4820199<A, B> c_4820199, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return C_5898693.familyOptic(
            i -> this.m_2767141(this.f_2989846.m_8351830(c_4820199, c_9475358, c_94753582), this.f_4960880.m_8351830(c_4820199, c_9475358, c_94753582), i)
        );
    }

    private <A, B, LS, RS, LT, RT> C_5812354<A, B> m_2767141(final C_4820199<A, B> c_4820199, final C_4820199<A, B> c_48201992, final int i) {
        final TypeToken<TraversalP.Mu> typeToken = TraversalP.Mu.f_4082553;
        return new C_5812354<>(
            ImmutableSet.of(typeToken),
            new Traversal<C_6158535<LS, RS>, C_6158535<LT, RT>, A, B>() {
                @Override
                public <F> C_7644056<C_6158535<LS, RS>, C_5938125<F, C_6158535<LT, RT>>> m_8712408(
                    C_5045468<F, ?> c_5045468, C_7644056<A, C_5938125<F, B>> c_7644056
                ) {
                    return c_6158535 -> c_6158535.m_5023407(
                        object -> {
                            C_5812354<A, B> c_5812354 = c_4820199.apply(i);
                            Traversal<LS, LT, A, B> traversal = Optics.m_2863695(
                                (Optic<? super TraversalP.Mu, LS, LT, A, B>)c_5812354.m_8946935()
                                    .m_3790192(c_5812354.m_2788362(), typeToken)
                                    .orElseThrow(IllegalArgumentException::new)
                            );
                            return c_5045468.m_7248180(C_6158535::m_2008699, traversal.m_8712408(c_5045468, c_7644056).apply((LS)object));
                        },
                        object -> {
                            C_5812354<A, B> c_5812354 = c_48201992.apply(i);
                            Traversal<RS, RT, A, B> traversal = Optics.m_2863695(
                                (Optic<? super TraversalP.Mu, RS, RT, A, B>)c_5812354.m_8946935()
                                    .m_3790192(c_5812354.m_2788362(), typeToken)
                                    .orElseThrow(IllegalArgumentException::new)
                            );
                            return c_5045468.m_7248180(C_6158535::m_8444405, traversal.m_8712408(c_5045468, c_7644056).apply((RS)object));
                        }
                    );
                }
            }
        );
    }

    @Override
    public IntFunction<C_6024409<?, ?>> m_4562459(C_5898693 c_5898693, IntFunction<C_6024409<?, ?>> intFunction) {
        return i -> {
            C_6024409<?, ?> c_6024409 = this.f_2989846.m_4562459(c_5898693, intFunction).apply(i);
            C_6024409<?, ?> c_60244092 = this.f_4960880.m_4562459(c_5898693, intFunction).apply(i);
            return this.m_9327677(this.m_7227092(c_5898693).apply(i), c_6024409, c_60244092);
        };
    }

    private <L, R> C_6024409<?, ?> m_9327677(C_9475358<?> c_9475358, C_6024409<L, ?> c_6024409, C_6024409<R, ?> c_60244092) {
        return ((C_0958966.C_5895237)c_9475358).m_2561012(c_6024409, c_60244092);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_0958966)) {
            return false;
        }

        C_0958966 c_0958966 = (C_0958966)object;
        return Objects.equals(this.f_2989846, c_0958966.f_2989846) && Objects.equals(this.f_4960880, c_0958966.f_4960880);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_2989846, this.f_4960880);
    }

    @Override
    public String toString() {
        return "(" + this.f_2989846 + " | " + this.f_4960880 + ")";
    }

    public static final class C_5895237<F, G> extends C_9475358<C_6158535<F, G>> {
        protected final C_9475358<F> f_2668680;
        protected final C_9475358<G> f_7874074;

        public C_5895237(C_9475358<F> c_9475358, C_9475358<G> c_94753582) {
            this.f_2668680 = c_9475358;
            this.f_7874074 = c_94753582;
        }

        @Override
        public C_6024409<C_6158535<F, G>, ?> m_7956469(C_6383824 c_6383824, boolean bl) {
            return this.m_2561012(this.f_2668680.m_7075892(c_6383824), this.f_7874074.m_7075892(c_6383824));
        }

        public <F2, G2> C_6024409<C_6158535<F, G>, ?> m_2561012(C_6024409<F, F2> c_6024409, C_6024409<G, G2> c_60244092) {
            C_6024409<C_6158535<F, G>, C_6158535<F2, G>> c_60244093 = m_3605525(this, this.f_2668680, this.f_7874074, c_6024409);
            C_6024409<C_6158535<F2, G>, C_6158535<F2, G2>> c_60244094 = m_8364974(
                c_60244093.m_3758623().m_5158306(), c_6024409.m_3758623().m_5158306(), this.f_7874074, c_60244092
            );
            return c_60244094.m_2705785(c_60244093);
        }

        private static <F, G, F2> C_6024409<C_6158535<F, G>, C_6158535<F2, G>> m_3605525(
            C_9475358<C_6158535<F, G>> c_9475358, C_9475358<F> c_94753582, C_9475358<G> c_94753583, C_6024409<F, F2> c_6024409
        ) {
            return C_9475358.m_7047252(c_9475358, c_6024409, C_5119210.m_8743482(c_94753582, c_94753583, c_6024409.m_3758623().m_5158306()));
        }

        private static <F, G, G2> C_6024409<C_6158535<F, G>, C_6158535<F, G2>> m_8364974(
            C_9475358<C_6158535<F, G>> c_9475358, C_9475358<F> c_94753582, C_9475358<G> c_94753583, C_6024409<G, G2> c_6024409
        ) {
            return C_9475358.m_7047252(c_9475358, c_6024409, C_5119210.m_3467056(c_94753582, c_94753583, c_6024409.m_3758623().m_5158306()));
        }

        @Override
        public C_4932706 m_3750427() {
            return C_3580359.m_8327565(this.f_2668680.m_0749758(), this.f_7874074.m_0749758());
        }

        @Override
        public Optional<C_9100291.C_1267420<?>> m_6137936(String string, int i) {
            return Utils.m_6928282(this.f_2668680.m_6137936(string, i), () -> this.f_7874074.m_6137936(string, i));
        }

        @Override
        public Optional<C_9475358<?>> m_9558799(int i) {
            return Utils.m_6928282(this.f_2668680.m_9558799(i), () -> this.f_7874074.m_9558799(i));
        }

        @Override
        public <T> C_3327223<T, Optional<C_6158535<F, G>>> m_8207017(C_8785082<T> c_8785082, T object) {
            C_3327223<T, Optional<C_6158535<F, G>>> c_3327223 = this.f_2668680
                .m_8207017(c_8785082, object)
                .m_2027688(optional -> optional.map(C_6158535::m_2008699));
            return c_3327223.m_2074969().isPresent()
                ? c_3327223
                : this.f_7874074.m_8207017(c_8785082, object).m_2027688(optional -> optional.map(C_6158535::m_8444405));
        }

        public <T> T m_7349089(C_8785082<T> c_8785082, T object, C_6158535<F, G> c_6158535) {
            return c_6158535.m_5023407(
                object2 -> this.f_2668680.m_7349089(c_8785082, object, (F)object2), object2 -> this.f_7874074.m_7349089(c_8785082, object, (G)object2)
            );
        }

        @Override
        public String toString() {
            return "(" + this.f_2668680 + " | " + this.f_7874074 + ")";
        }

        @Override
        public boolean m_4705506(Object object, boolean bl) {
            if (!(object instanceof C_0958966.C_5895237)) {
                return false;
            }

            C_0958966.C_5895237<?, ?> c_5895237 = (C_0958966.C_5895237<?, ?>)object;
            return this.f_2668680.m_4705506(c_5895237.f_2668680, bl) && this.f_7874074.m_4705506(c_5895237.f_7874074, bl);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_2668680, this.f_7874074);
        }

        @Override
        public Optional<C_9475358<?>> m_5412115(String string) {
            return Utils.m_6928282(this.f_2668680.m_5412115(string), () -> this.f_7874074.m_5412115(string));
        }

        @Override
        public Optional<C_6158535<F, G>> m_3233261(C_8785082<?> c_8785082) {
            return Utils.m_6928282(
                this.f_7874074.m_3233261(c_8785082).map(C_6158535::m_8444405), () -> this.f_2668680.m_3233261(c_8785082).map(C_6158535::m_2008699)
            );
        }

        private static <A, B, LS, RS, LT, RT> C_5119210<C_6158535<LS, RS>, C_6158535<LT, RT>, A, B> m_2524898(
            final C_5119210<LS, LT, A, B> c_5119210, final C_5119210<RS, RT, A, B> c_51192102
        ) {
            final TypeToken<TraversalP.Mu> typeToken = TraversalP.Mu.f_4082553;
            return new C_5119210<>(
                typeToken,
                C_3580359.m_4619582(c_5119210.m_7823528(), c_51192102.m_7823528()),
                C_3580359.m_4619582(c_5119210.m_4240683(), c_51192102.m_4240683()),
                c_5119210.m_2183758(),
                c_5119210.m_1702592(),
                new Traversal<C_6158535<LS, RS>, C_6158535<LT, RT>, A, B>() {
                    @Override
                    public <F> C_7644056<C_6158535<LS, RS>, C_5938125<F, C_6158535<LT, RT>>> m_8712408(
                        C_5045468<F, ?> c_5045468, C_7644056<A, C_5938125<F, B>> c_7644056
                    ) {
                        return c_6158535 -> c_6158535.m_5023407(
                            object -> {
                                Traversal<LS, LT, A, B> traversal = Optics.m_2863695(
                                    c_5119210.m_6143692().m_3790192(c_5119210.m_1043375(), typeToken).orElseThrow(IllegalArgumentException::new)
                                );
                                return c_5045468.m_7248180(C_6158535::m_2008699, traversal.m_8712408(c_5045468, c_7644056).apply((LS)object));
                            },
                            object -> {
                                Traversal<RS, RT, A, B> traversal = Optics.m_2863695(
                                    c_51192102.m_6143692().m_3790192(c_51192102.m_1043375(), typeToken).orElseThrow(IllegalArgumentException::new)
                                );
                                return c_5045468.m_7248180(C_6158535::m_8444405, traversal.m_8712408(c_5045468, c_7644056).apply((RS)object));
                            }
                        );
                    }
                }
            );
        }

        @Override
        public <FT, FR> C_6158535<C_5119210<C_6158535<F, G>, ?, FT, FR>, C_9475358.C_6975227> m_3731442(
            C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
        ) {
            C_6158535<C_5119210<F, ?, FT, FR>, C_9475358.C_6975227> c_6158535 = this.f_2668680.m_2851062(c_9475358, c_94753582, c_4257505, bl);
            C_6158535<C_5119210<G, ?, FT, FR>, C_9475358.C_6975227> c_61585352 = this.f_7874074.m_2851062(c_9475358, c_94753582, c_4257505, bl);
            if (c_6158535.m_7921583().isPresent() && c_61585352.m_7921583().isPresent()) {
                return C_6158535.m_2008699(m_2524898(c_6158535.m_7921583().get(), c_61585352.m_7921583().get()));
            } else {
                return c_6158535.m_7921583().isPresent() ? c_6158535.m_4062417(this::m_0845709) : c_61585352.m_4062417(this::m_2402061);
            }
        }

        private <FT, FR, F2> C_5119210<C_6158535<F, G>, ?, FT, FR> m_0845709(C_5119210<F, F2, FT, FR> c_5119210) {
            return C_5119210.m_8743482(c_5119210.m_7823528(), this.f_7874074, c_5119210.m_4240683()).m_9597593(c_5119210);
        }

        private <FT, FR, G2> C_5119210<C_6158535<F, G>, ?, FT, FR> m_2402061(C_5119210<G, G2, FT, FR> c_5119210) {
            return C_5119210.m_3467056(this.f_2668680, c_5119210.m_7823528(), c_5119210.m_4240683()).m_9597593(c_5119210);
        }
    }
}

