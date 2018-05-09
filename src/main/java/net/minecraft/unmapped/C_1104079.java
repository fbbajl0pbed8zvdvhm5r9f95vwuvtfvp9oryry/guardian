package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Objects;
import java.util.function.IntFunction;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.profunctors.AffineP;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;

public final class C_1104079 implements C_4932706 {
    private final C_9475358<?> f_9025973;

    public C_1104079(C_9475358<?> c_9475358) {
        this.f_9025973 = c_9475358;
    }

    @Override
    public int m_8476351() {
        return 0;
    }

    @Override
    public C_5898693 m_7227092(C_5898693 c_5898693) {
        return new C_5898693() {
            @Override
            public C_9475358<?> apply(int i) {
                return C_1104079.this.f_9025973;
            }
        };
    }

    @Override
    public <A, B> C_4820199<A, B> m_8351830(C_4820199<A, B> c_4820199, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        if (Objects.equals(this.f_9025973, c_9475358)) {
            return C_5898693.familyOptic(i -> new C_5812354<>(ImmutableSet.of(Profunctor.Mu.f_3218631), Optics.m_5077650()));
        }

        C_5119210<?, ?, A, B> c_5119210 = this.m_0212909(this.f_9025973, c_9475358, c_94753582);
        return C_5898693.familyOptic(i -> new C_5812354<>(c_5119210.m_1043375(), c_5119210.m_6143692()));
    }

    private <T, A, B> C_5119210<T, T, A, B> m_0212909(C_9475358<T> c_9475358, C_9475358<A> c_94753582, C_9475358<B> c_94753583) {
        return new C_5119210<>(
            AffineP.Mu.f_3634673, c_9475358, c_9475358, c_94753582, c_94753583, Optics.m_9017431(C_6158535::m_2008699, (object, object2) -> object2)
        );
    }

    @Override
    public IntFunction<C_6024409<?, ?>> m_4562459(C_5898693 c_5898693, IntFunction<C_6024409<?, ?>> intFunction) {
        return i -> C_6024409.m_9107684(this.f_9025973);
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof C_1104079 && Objects.equals(this.f_9025973, ((C_1104079)object).f_9025973);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_9025973);
    }

    @Override
    public String toString() {
        return "Const[" + this.f_9025973 + "]";
    }

    public abstract static class C_7194046<A> extends C_9475358<A> {
        @Override
        public boolean m_4705506(Object object, boolean bl) {
            return this == object;
        }

        @Override
        public C_4932706 m_3750427() {
            return C_3580359.m_7181426(this);
        }
    }
}

