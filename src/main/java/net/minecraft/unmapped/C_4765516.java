package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;

public final class C_4765516 implements C_4932706 {
    private final String f_8331566;
    private final int f_5296684;
    private final C_4932706 f_9373451;

    public C_4765516(String string, int i, C_4932706 c_4932706) {
        this.f_8331566 = string;
        this.f_5296684 = i;
        this.f_9373451 = c_4932706;
    }

    @Override
    public int m_8476351() {
        return Math.max(this.f_5296684 + 1, this.f_9373451.m_8476351());
    }

    @Override
    public C_5898693 m_7227092(final C_5898693 c_5898693) {
        return new C_5898693() {
            @Override
            public C_9475358<?> apply(int i) {
                if (i < 0) {
                    throw new IndexOutOfBoundsException();
                } else {
                    return new C_4765516.C_7696650<>(
                        C_4765516.this.f_8331566, i, C_4765516.this.f_5296684, C_4765516.this.f_9373451.m_7227092(c_5898693).apply(i)
                    );
                }
            }
        };
    }

    @Override
    public <A, B> C_4820199<A, B> m_8351830(C_4820199<A, B> c_4820199, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return C_5898693.familyOptic(i -> this.f_9373451.m_8351830(c_4820199, c_9475358, c_94753582).apply(i));
    }

    @Override
    public IntFunction<C_6024409<?, ?>> m_4562459(C_5898693 c_5898693, IntFunction<C_6024409<?, ?>> intFunction) {
        return i -> {
            C_6024409<?, ?> c_6024409 = this.f_9373451.m_4562459(c_5898693, intFunction).apply(i);
            return this.m_5870324(c_5898693, i, c_6024409);
        };
    }

    private <A> C_6024409<?, ?> m_5870324(C_5898693 c_5898693, int i, C_6024409<A, ?> c_6024409) {
        return C_4765516.C_7696650.m_4015979((C_4765516.C_7696650<?>)this.m_7227092(c_5898693).apply(i), c_6024409);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_4765516)) {
            return false;
        }

        C_4765516 c_4765516 = (C_4765516)object;
        return Objects.equals(this.f_8331566, c_4765516.f_8331566)
            && this.f_5296684 == c_4765516.f_5296684
            && Objects.equals(this.f_9373451, c_4765516.f_9373451);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_8331566, this.f_5296684, this.f_9373451);
    }

    @Override
    public String toString() {
        return "Tag[" + this.f_8331566 + ", " + this.f_5296684 + ": " + this.f_9373451 + "]";
    }

    public static final class C_7696650<A> extends C_9475358<A> {
        private final String f_7803866;
        private final int f_4618311;
        private final int f_8484141;
        private final C_9475358<A> f_1031575;

        public C_7696650(String string, int i, int j, C_9475358<A> c_9475358) {
            this.f_7803866 = string;
            this.f_4618311 = i;
            this.f_8484141 = j;
            this.f_1031575 = c_9475358;
        }

        @Override
        public <T> C_3327223<T, Optional<A>> m_8207017(C_8785082<T> c_8785082, T object) {
            return this.f_4618311 != this.f_8484141 ? C_3327223.m_4516495(object, Optional.empty()) : this.f_1031575.m_8207017(c_8785082, object);
        }

        @Override
        public <T> T m_7349089(C_8785082<T> c_8785082, T object, A object2) {
            return this.f_1031575.m_7349089(c_8785082, object, object2);
        }

        public static <A, B> C_6024409<A, ?> m_4015979(C_4765516.C_7696650<A> c_7696650, C_6024409<A, B> c_6024409) {
            return Objects.equals(c_6024409.m_3758623().m_7649838(), C_9972680.m_9652410())
                ? C_6024409.m_9107684(c_7696650)
                : C_9475358.m_7047252(
                    c_7696650, c_6024409, m_3424477(c_7696650, C_5119210.m_6147061(c_6024409.m_3758623().m_5056772(), c_6024409.m_3758623().m_5158306()))
                );
        }

        @Override
        public C_6024409<A, ?> m_7956469(C_6383824 c_6383824, boolean bl) {
            return m_4015979(this, this.f_1031575.m_7075892(c_6383824));
        }

        @Override
        public C_4932706 m_3750427() {
            return C_3580359.m_4721363(this.f_7803866, this.f_8484141, this.f_1031575.m_0749758());
        }

        @Override
        public Optional<C_9100291.C_1267420<?>> m_6137936(String string, int i) {
            return i == this.f_8484141 ? this.f_1031575.m_6137936(string, i) : Optional.empty();
        }

        @Override
        public Optional<C_9475358<?>> m_9558799(int i) {
            return i == this.f_8484141 ? Optional.of(this.f_1031575) : Optional.empty();
        }

        @Override
        public Optional<C_9475358<?>> m_5412115(String string) {
            return this.f_4618311 == this.f_8484141 ? this.f_1031575.m_5412115(string) : Optional.empty();
        }

        @Override
        public Optional<A> m_3233261(C_8785082<?> c_8785082) {
            return this.f_4618311 == this.f_8484141 ? this.f_1031575.m_3233261(c_8785082) : Optional.empty();
        }

        @Override
        public <FT, FR> C_6158535<C_5119210<A, ?, FT, FR>, C_9475358.C_6975227> m_3731442(
            C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
        ) {
            return this.f_4618311 != this.f_8484141
                ? C_6158535.m_8444405(new C_9475358.C_6975227("Incorrect index in CheckType"))
                : this.f_1031575.m_2851062(c_9475358, c_94753582, c_4257505, bl).m_4062417(c_5119210 -> m_3424477(this, (C_5119210<A, ?, FT, FR>)c_5119210));
        }

        protected static <A, B, FT, FR> C_5119210<A, B, FT, FR> m_3424477(C_4765516.C_7696650<A> c_7696650, C_5119210<A, B, FT, FR> c_5119210) {
            return new C_5119210<>(
                c_5119210.m_1043375(),
                c_7696650,
                new C_4765516.C_7696650<>(c_7696650.f_7803866, c_7696650.f_4618311, c_7696650.f_8484141, c_5119210.m_4240683()),
                c_5119210.m_2183758(),
                c_5119210.m_1702592(),
                c_5119210.m_6143692()
            );
        }

        @Override
        public String toString() {
            return "TypeTag[" + this.f_4618311 + "~" + this.f_8484141 + "][" + this.f_7803866 + ": " + this.f_1031575 + "]";
        }

        @Override
        public boolean m_4705506(Object object, boolean bl) {
            if (!(object instanceof C_4765516.C_7696650)) {
                return false;
            }

            C_4765516.C_7696650<?> c_7696650 = (C_4765516.C_7696650<?>)object;
            return this.f_4618311 == c_7696650.f_4618311 && this.f_8484141 == c_7696650.f_8484141 && this.f_1031575.m_4705506(c_7696650.f_1031575, bl);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_4618311, this.f_8484141, this.f_1031575);
        }
    }
}

