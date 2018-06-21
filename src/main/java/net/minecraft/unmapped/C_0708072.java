package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;

public final class C_0708072 implements C_4932706 {
    private final String f_4329971;
    private final C_4932706 f_1171659;

    public C_0708072(String string, C_4932706 c_4932706) {
        this.f_4329971 = string;
        this.f_1171659 = c_4932706;
    }

    @Override
    public int m_8476351() {
        return this.f_1171659.m_8476351();
    }

    @Override
    public C_5898693 m_7227092(C_5898693 c_5898693) {
        return i -> C_3580359.m_5125751(this.f_4329971, this.f_1171659.m_7227092(c_5898693).apply(i));
    }

    @Override
    public <A, B> C_4820199<A, B> m_8351830(C_4820199<A, B> c_4820199, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return C_5898693.familyOptic(i -> this.f_1171659.m_8351830(c_4820199, c_9475358, c_94753582).apply(i));
    }

    @Override
    public IntFunction<C_6024409<?, ?>> m_4562459(C_5898693 c_5898693, IntFunction<C_6024409<?, ?>> intFunction) {
        return i -> {
            C_6024409<?, ?> c_6024409 = this.f_1171659.m_4562459(c_5898693, intFunction).apply(i);
            return this.m_5925803(c_5898693, i, c_6024409);
        };
    }

    private <A> C_6024409<C_3327223<String, A>, ?> m_5925803(C_5898693 c_5898693, int i, C_6024409<A, ?> c_6024409) {
        return C_0708072.C_3258014.m_0342597((C_0708072.C_3258014<A>)this.m_7227092(c_5898693).apply(i), c_6024409);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_0708072)) {
            return false;
        }

        C_0708072 c_0708072 = (C_0708072)object;
        return Objects.equals(this.f_4329971, c_0708072.f_4329971) && Objects.equals(this.f_1171659, c_0708072.f_1171659);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_4329971, this.f_1171659);
    }

    @Override
    public String toString() {
        return "NamedTypeTag[" + this.f_4329971 + ": " + this.f_1171659 + "]";
    }

    public static final class C_3258014<A> extends C_9475358<C_3327223<String, A>> {
        protected final String f_4105597;
        protected final C_9475358<A> f_9589889;

        public C_3258014(String string, C_9475358<A> c_9475358) {
            this.f_4105597 = string;
            this.f_9589889 = c_9475358;
        }

        public static <A, B> C_6024409<C_3327223<String, A>, ?> m_0342597(C_0708072.C_3258014<A> c_3258014, C_6024409<A, B> c_6024409) {
            return Objects.equals(c_6024409.m_3758623().m_7649838(), C_9972680.m_9652410())
                ? C_6024409.m_9107684(c_3258014)
                : m_7047252(
                    c_3258014,
                    c_6024409,
                    m_6871713(c_3258014.f_4105597, C_5119210.m_6147061(c_6024409.m_3758623().m_5056772(), c_6024409.m_3758623().m_5158306()))
                );
        }

        @Override
        public C_6024409<C_3327223<String, A>, ?> m_7956469(C_6383824 c_6383824, boolean bl) {
            C_6024409<A, ?> c_6024409 = this.f_9589889.m_7075892(c_6383824);
            return m_0342597(this, c_6024409);
        }

        @Override
        public C_4932706 m_3750427() {
            return C_3580359.m_1659188(this.f_4105597, this.f_9589889.m_0749758());
        }

        @Override
        public Optional<C_9100291.C_1267420<?>> m_6137936(String string, int i) {
            return this.f_9589889.m_6137936(string, i);
        }

        @Override
        public Optional<C_9475358<?>> m_9558799(int i) {
            return this.f_9589889.m_9558799(i);
        }

        @Override
        public <T> C_3327223<T, Optional<C_3327223<String, A>>> m_8207017(C_8785082<T> c_8785082, T object) {
            return this.f_9589889.m_8207017(c_8785082, object).m_2027688(optional -> optional.map(objectx -> C_3327223.m_4516495(this.f_4105597, (A)objectx)));
        }

        public <T> T m_7349089(C_8785082<T> c_8785082, T object, C_3327223<String, A> c_3327223) {
            if (!Objects.equals(c_3327223.m_1278000(), this.f_4105597)) {
                throw new IllegalStateException("Named type name doesn't match: expected: " + this.f_4105597 + ", got: " + c_3327223.m_1278000());
            } else {
                return this.f_9589889.m_7349089(c_8785082, object, c_3327223.m_2074969());
            }
        }

        @Override
        public String toString() {
            return "NamedType[\"" + this.f_4105597 + "\", " + this.f_9589889 + "]";
        }

        @Override
        public boolean m_4705506(Object object, boolean bl) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof C_0708072.C_3258014)) {
                return false;
            }

            C_0708072.C_3258014<?> c_3258014 = (C_0708072.C_3258014<?>)object;
            return Objects.equals(this.f_4105597, c_3258014.f_4105597) && this.f_9589889.m_4705506(c_3258014.f_9589889, bl);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_4105597, this.f_9589889);
        }

        @Override
        public Optional<C_9475358<?>> m_5412115(String string) {
            return this.f_9589889.m_5412115(string);
        }

        @Override
        public Optional<C_3327223<String, A>> m_3233261(C_8785082<?> c_8785082) {
            return this.f_9589889.m_3233261(c_8785082).map(object -> C_3327223.m_4516495(this.f_4105597, (A)object));
        }

        @Override
        public <FT, FR> C_6158535<C_5119210<C_3327223<String, A>, ?, FT, FR>, C_9475358.C_6975227> m_3731442(
            C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
        ) {
            return this.f_9589889
                .m_2851062(c_9475358, c_94753582, c_4257505, bl)
                .m_4062417(c_5119210 -> m_6871713(this.f_4105597, (C_5119210<A, ?, FT, FR>)c_5119210));
        }

        protected static <A, B, FT, FR> C_5119210<C_3327223<String, A>, C_3327223<String, B>, FT, FR> m_6871713(
            String string, C_5119210<A, B, FT, FR> c_5119210
        ) {
            Builder builder = ImmutableSet.builder();
            builder.addAll(c_5119210.m_1043375());
            builder.add(Cartesian.Mu.f_6357125);
            return new C_5119210<>(
                builder.build(),
                C_3580359.m_5125751(string, c_5119210.m_7823528()),
                C_3580359.m_5125751(string, c_5119210.m_4240683()),
                c_5119210.m_2183758(),
                c_5119210.m_1702592(),
                Optics.m_8615093().m_1898193(c_5119210.m_6143692())
            );
        }
    }
}

