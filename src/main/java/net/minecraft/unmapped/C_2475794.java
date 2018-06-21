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

public final class C_2475794 implements C_4932706 {
    private final C_4932706 f_4327759;
    private final C_4932706 f_7720118;

    public C_2475794(C_4932706 c_4932706, C_4932706 c_49327062) {
        this.f_4327759 = c_4932706;
        this.f_7720118 = c_49327062;
    }

    @Override
    public int m_8476351() {
        return Math.max(this.f_4327759.m_8476351(), this.f_7720118.m_8476351());
    }

    @Override
    public C_5898693 m_7227092(final C_5898693 c_5898693) {
        return new C_5898693() {
            @Override
            public C_9475358<?> apply(int i) {
                return C_3580359.m_3054816(C_2475794.this.f_4327759.m_7227092(c_5898693).apply(i), C_2475794.this.f_7720118.m_7227092(c_5898693).apply(i));
            }
        };
    }

    @Override
    public <A, B> C_4820199<A, B> m_8351830(C_4820199<A, B> c_4820199, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return C_5898693.familyOptic(
            i -> this.m_5820199(this.f_4327759.m_8351830(c_4820199, c_9475358, c_94753582), this.f_7720118.m_8351830(c_4820199, c_9475358, c_94753582), i)
        );
    }

    private <A, B, LS, RS, LT, RT> C_5812354<A, B> m_5820199(C_4820199<A, B> c_4820199, C_4820199<A, B> c_48201992, int i) {
        TypeToken<TraversalP.Mu> typeToken = TraversalP.Mu.f_4082553;
        C_5812354<A, B> c_5812354 = c_4820199.apply(i);
        C_5812354<A, B> c_58123542 = c_48201992.apply(i);
        Optic<? super TraversalP.Mu, ?, ?, A, B> optic = c_5812354.m_8946935()
            .m_3790192(c_5812354.m_2788362(), typeToken)
            .orElseThrow(IllegalArgumentException::new);
        Optic<? super TraversalP.Mu, ?, ?, A, B> optic2 = c_58123542.m_8946935()
            .m_3790192(c_58123542.m_2788362(), typeToken)
            .orElseThrow(IllegalArgumentException::new);
        final Traversal<LS, LT, A, B> traversal = Optics.m_2863695((Optic<? super TraversalP.Mu, LS, LT, A, B>)optic);
        final Traversal<RS, RT, A, B> traversal2 = Optics.m_2863695((Optic<? super TraversalP.Mu, RS, RT, A, B>)optic2);
        return new C_5812354<>(
            ImmutableSet.of(typeToken),
            new Traversal<C_3327223<LS, RS>, C_3327223<LT, RT>, A, B>() {
                @Override
                public <F> C_7644056<C_3327223<LS, RS>, C_5938125<F, C_3327223<LT, RT>>> m_8712408(
                    C_5045468<F, ?> c_5045468, C_7644056<A, C_5938125<F, B>> c_7644056
                ) {
                    return c_3327223 -> c_5045468.m_2312658(
                        C_3327223::m_4516495,
                        (C_5938125<F, F>)traversal.m_8712408(c_5045468, c_7644056).apply(c_3327223.m_1278000()),
                        traversal2.m_8712408(c_5045468, c_7644056).apply(c_3327223.m_2074969())
                    );
                }
            }
        );
    }

    @Override
    public IntFunction<C_6024409<?, ?>> m_4562459(C_5898693 c_5898693, IntFunction<C_6024409<?, ?>> intFunction) {
        return i -> {
            C_6024409<?, ?> c_6024409 = this.f_4327759.m_4562459(c_5898693, intFunction).apply(i);
            C_6024409<?, ?> c_60244092 = this.f_7720118.m_4562459(c_5898693, intFunction).apply(i);
            return this.m_8202625(this.m_7227092(c_5898693).apply(i), c_6024409, c_60244092);
        };
    }

    private <L, R> C_6024409<?, ?> m_8202625(C_9475358<?> c_9475358, C_6024409<L, ?> c_6024409, C_6024409<R, ?> c_60244092) {
        return ((C_2475794.C_1298858)c_9475358).m_9649842(c_6024409, c_60244092);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_2475794)) {
            return false;
        }

        C_2475794 c_2475794 = (C_2475794)object;
        return Objects.equals(this.f_4327759, c_2475794.f_4327759) && Objects.equals(this.f_7720118, c_2475794.f_7720118);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_4327759, this.f_7720118);
    }

    @Override
    public String toString() {
        return "(" + this.f_4327759 + ", " + this.f_7720118 + ")";
    }

    public static final class C_1298858<F, G> extends C_9475358<C_3327223<F, G>> {
        protected final C_9475358<F> f_7216178;
        protected final C_9475358<G> f_2526425;

        public C_1298858(C_9475358<F> c_9475358, C_9475358<G> c_94753582) {
            this.f_7216178 = c_9475358;
            this.f_2526425 = c_94753582;
        }

        @Override
        public C_6024409<C_3327223<F, G>, ?> m_7956469(C_6383824 c_6383824, boolean bl) {
            return this.m_9649842(this.f_7216178.m_7075892(c_6383824), this.f_2526425.m_7075892(c_6383824));
        }

        public <F2, G2> C_6024409<C_3327223<F, G>, ?> m_9649842(C_6024409<F, F2> c_6024409, C_6024409<G, G2> c_60244092) {
            C_6024409<C_3327223<F, G>, C_3327223<F2, G>> c_60244093 = m_4305289(this, this.f_7216178, this.f_2526425, c_6024409);
            C_6024409<C_3327223<F2, G>, C_3327223<F2, G2>> c_60244094 = m_8969083(
                c_60244093.m_3758623().m_5158306(), c_6024409.m_3758623().m_5158306(), this.f_2526425, c_60244092
            );
            return c_60244094.m_2705785(c_60244093);
        }

        private static <F, G, F2> C_6024409<C_3327223<F, G>, C_3327223<F2, G>> m_4305289(
            C_9475358<C_3327223<F, G>> c_9475358, C_9475358<F> c_94753582, C_9475358<G> c_94753583, C_6024409<F, F2> c_6024409
        ) {
            return C_9475358.m_7047252(c_9475358, c_6024409, C_5119210.m_3536050(c_94753582, c_94753583, c_6024409.m_3758623().m_5158306()));
        }

        private static <F, G, G2> C_6024409<C_3327223<F, G>, C_3327223<F, G2>> m_8969083(
            C_9475358<C_3327223<F, G>> c_9475358, C_9475358<F> c_94753582, C_9475358<G> c_94753583, C_6024409<G, G2> c_6024409
        ) {
            return C_9475358.m_7047252(c_9475358, c_6024409, C_5119210.m_1576388(c_94753582, c_94753583, c_6024409.m_3758623().m_5158306()));
        }

        @Override
        public C_4932706 m_3750427() {
            return C_3580359.m_1344501(this.f_7216178.m_0749758(), this.f_2526425.m_0749758());
        }

        @Override
        public Optional<C_9100291.C_1267420<?>> m_6137936(String string, int i) {
            return Utils.m_6928282(this.f_7216178.m_6137936(string, i), () -> this.f_2526425.m_6137936(string, i));
        }

        @Override
        public Optional<C_9475358<?>> m_9558799(int i) {
            return Utils.m_6928282(this.f_7216178.m_9558799(i), () -> this.f_2526425.m_9558799(i));
        }

        @Override
        public <T> C_3327223<T, Optional<C_3327223<F, G>>> m_8207017(C_8785082<T> c_8785082, T object) {
            C_3327223<T, Optional<F>> c_3327223 = this.f_7216178.m_8207017(c_8785082, object);
            if (c_3327223.m_2074969().isPresent()) {
                C_3327223<T, Optional<G>> c_33272232 = this.f_2526425.m_8207017(c_8785082, c_3327223.m_1278000());
                if (c_33272232.m_2074969().isPresent()) {
                    return C_3327223.m_4516495(
                        c_33272232.m_1278000(), Optional.of(C_3327223.m_4516495(c_3327223.m_2074969().get(), c_33272232.m_2074969().get()))
                    );
                }
            }

            return C_3327223.m_4516495(object, Optional.empty());
        }

        public <T> T m_7349089(C_8785082<T> c_8785082, T object, C_3327223<F, G> c_3327223) {
            return this.f_2526425.m_7349089(c_8785082, this.f_7216178.m_7349089(c_8785082, object, c_3327223.m_1278000()), c_3327223.m_2074969());
        }

        @Override
        public String toString() {
            return "(" + this.f_7216178 + ", " + this.f_2526425 + ")";
        }

        @Override
        public boolean m_4705506(Object object, boolean bl) {
            if (!(object instanceof C_2475794.C_1298858)) {
                return false;
            }

            C_2475794.C_1298858<?, ?> c_1298858 = (C_2475794.C_1298858<?, ?>)object;
            return this.f_7216178.m_4705506(c_1298858.f_7216178, bl) && this.f_2526425.m_4705506(c_1298858.f_2526425, bl);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_7216178, this.f_2526425);
        }

        @Override
        public Optional<C_9475358<?>> m_5412115(String string) {
            return Utils.m_6928282(this.f_7216178.m_5412115(string), () -> this.f_2526425.m_5412115(string));
        }

        @Override
        public Optional<C_3327223<F, G>> m_3233261(C_8785082<?> c_8785082) {
            return this.f_7216178
                .m_3233261(c_8785082)
                .flatMap(object -> this.f_2526425.m_3233261(c_8785082).map(object2 -> C_3327223.m_4516495((F)object, (G)object2)));
        }

        @Override
        public <FT, FR> C_6158535<C_5119210<C_3327223<F, G>, ?, FT, FR>, C_9475358.C_6975227> m_3731442(
            C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
        ) {
            C_6158535<C_5119210<F, ?, FT, FR>, C_9475358.C_6975227> c_6158535 = this.f_7216178.m_2851062(c_9475358, c_94753582, c_4257505, bl);
            return c_6158535.m_5023407(this::m_3922859, c_6975227 -> {
                C_6158535<C_5119210<G, ?, FT, FR>, C_9475358.C_6975227> c_6158535x = this.f_2526425.m_2851062(c_9475358, c_94753582, c_4257505, bl);
                return c_6158535x.m_4062417(this::m_7534810);
            });
        }

        private <FT, F2, FR> C_6158535<C_5119210<C_3327223<F, G>, ?, FT, FR>, C_9475358.C_6975227> m_3922859(C_5119210<F, F2, FT, FR> c_5119210) {
            return C_6158535.m_2008699(C_5119210.m_3536050(c_5119210.m_7823528(), this.f_2526425, c_5119210.m_4240683()).m_9597593(c_5119210));
        }

        private <FT, G2, FR> C_5119210<C_3327223<F, G>, ?, FT, FR> m_7534810(C_5119210<G, G2, FT, FR> c_5119210) {
            return C_5119210.m_1576388(this.f_7216178, c_5119210.m_7823528(), c_5119210.m_4240683()).m_9597593(c_5119210);
        }
    }
}

