package net.minecraft.unmapped;

import java.util.BitSet;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import org.apache.commons.lang3.ObjectUtils;

public final class C_9978253 implements C_4932706 {
    private final int f_2535272;

    public C_9978253(int i) {
        this.f_2535272 = i;
    }

    @Override
    public int m_8476351() {
        return this.f_2535272 + 1;
    }

    @Override
    public C_5898693 m_7227092(C_5898693 c_5898693) {
        final C_9475358<?> c_9475358 = c_5898693.apply(this.f_2535272);
        return new C_5898693() {
            @Override
            public C_9475358<?> apply(int i) {
                return c_9475358;
            }
        };
    }

    @Override
    public <A, B> C_4820199<A, B> m_8351830(C_4820199<A, B> c_4820199, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return C_5898693.familyOptic(i -> c_4820199.apply(this.f_2535272));
    }

    @Override
    public IntFunction<C_6024409<?, ?>> m_4562459(C_5898693 c_5898693, IntFunction<C_6024409<?, ?>> intFunction) {
        return i -> {
            C_6024409<?, ?> c_6024409 = intFunction.apply(this.f_2535272);
            return this.m_1186892(c_5898693, c_6024409);
        };
    }

    public <S, T> C_6024409<S, T> m_1186892(C_5898693 c_5898693, C_6024409<S, T> c_6024409) {
        C_9475358<?> c_9475358 = c_5898693.apply(this.f_2535272);
        if (!(c_9475358 instanceof C_9978253.C_5636018)) {
            throw new IllegalArgumentException("Type error: Recursive point template template got a non-recursice type as an input.");
        }

        if (!Objects.equals(c_6024409.m_3758623().m_5056772(), ((C_9978253.C_5636018)c_9475358).m_2831821())) {
            throw new IllegalArgumentException("Type error: hmap function input type");
        }

        C_9978253.C_5636018<S> c_5636018 = (C_9978253.C_5636018<S>)c_9475358;
        C_9978253.C_5636018<T> c_56360182 = c_5636018.m_9652614().m_3298733(c_6024409.m_3758623().m_5158306(), null);
        BitSet bitSet = ObjectUtils.clone(c_6024409.m_9722118());
        bitSet.set(this.f_2535272);
        return C_6024409.m_3473324(C_2344460.m_9013576(c_5636018, c_56360182, c_6024409.m_3758623().m_7649838()), bitSet);
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof C_9978253 && this.f_2535272 == ((C_9978253)object).f_2535272;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_2535272);
    }

    @Override
    public String toString() {
        return "Id[" + this.f_2535272 + "]";
    }

    public static final class C_5636018<A> extends C_9475358<A> {
        private final C_2647136 f_4539664;
        private final int f_5426404;
        private final Supplier<C_9475358<A>> f_9577847;
        @Nullable
        private volatile C_9475358<A> f_5227569;

        public C_5636018(C_2647136 c_2647136, int i, Supplier<C_9475358<A>> supplier) {
            this.f_4539664 = c_2647136;
            this.f_5426404 = i;
            this.f_9577847 = supplier;
        }

        public C_2647136 m_9652614() {
            return this.f_4539664;
        }

        public C_9475358<A> m_2831821() {
            if (this.f_5227569 == null) {
                this.f_5227569 = this.f_9577847.get();
            }

            return this.f_5227569;
        }

        @Override
        public <T> C_3327223<T, Optional<A>> m_8207017(C_8785082<T> c_8785082, T object) {
            return this.m_2831821().m_8207017(c_8785082, object);
        }

        @Override
        public <T> T m_7349089(C_8785082<T> c_8785082, T object, A object2) {
            return this.m_2831821().m_7349089(c_8785082, object, object2);
        }

        @Override
        public C_6024409<A, ?> m_7956469(C_6383824 c_6383824, boolean bl) {
            return this.m_2831821().m_7956469(c_6383824, bl);
        }

        @Override
        public Optional<C_6024409<A, ?>> m_6795985(C_6383824 c_6383824, C_1141128 c_1141128, boolean bl) {
            return bl
                ? this.f_4539664.m_4306813(this.f_5426404, c_6383824, c_1141128).map(c_6024409 -> (C_6024409<A, ?>)c_6024409)
                : Optional.of(C_6024409.m_9107684(this));
        }

        @Override
        public C_4932706 m_3750427() {
            return C_3580359.m_6597691(this.f_5426404);
        }

        @Override
        public Optional<C_9100291.C_1267420<?>> m_6137936(String string, int i) {
            return this.m_2831821().m_6137936(string, this.f_5426404);
        }

        @Override
        public Optional<C_9475358<?>> m_9558799(int i) {
            return this.m_2831821().m_9558799(this.f_5426404);
        }

        @Override
        public Optional<C_9475358<?>> m_5412115(String string) {
            return this.m_2831821().m_5412115(string);
        }

        @Override
        public Optional<A> m_3233261(C_8785082<?> c_8785082) {
            return this.m_2831821().m_3233261(c_8785082);
        }

        @Override
        public <FT, FR> C_6158535<C_5119210<A, ?, FT, FR>, C_9475358.C_6975227> m_3731442(
            C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
        ) {
            return this.f_4539664.m_3150946(this.f_5426404, c_9475358, c_94753582, c_4257505, bl).m_4062417(c_5119210 -> {
                if (!Objects.equals(this, c_5119210.m_7823528())) {
                    throw new IllegalStateException(":/");
                } else {
                    return (C_5119210<A, ?, FT, FR>)c_5119210;
                }
            });
        }

        @Override
        public String toString() {
            return "MuType[" + this.f_4539664.m_1090798() + "_" + this.f_5426404 + "]";
        }

        @Override
        public boolean m_4705506(Object object, boolean bl) {
            if (!(object instanceof C_9978253.C_5636018)) {
                return false;
            }

            C_9978253.C_5636018<?> c_5636018 = (C_9978253.C_5636018<?>)object;
            return (bl || Objects.equals(this.f_4539664, c_5636018.f_4539664)) && this.f_5426404 == c_5636018.f_5426404;
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_4539664, this.f_5426404);
        }

        public C_2344460<A, A> m_3569448() {
            return C_2344460.m_9013576(this.m_2831821(), this, C_9972680.m_4693783(this));
        }
    }
}

