package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.util.datafix.optics.Optics;

final class C_6381892<A, B> extends C_7869828<B> {
    protected final C_7869828<C_0991312<Object, A, B>> f_9216886;
    protected final C_7869828<A> f_4171541;
    protected final C_9475358<A> f_9846794;

    public C_6381892(C_7869828<C_0991312<Object, A, B>> c_7869828, C_7869828<A> c_78698282, C_9475358<A> c_9475358) {
        this.f_9216886 = c_7869828;
        this.f_4171541 = c_78698282;
        this.f_9846794 = c_9475358;
    }

    @Override
    public Function<C_8785082<?>, B> m_7392724() {
        return c_8785082 -> Optics.m_1666121(this.f_9216886.m_7392724().apply(c_8785082)).apply(this.f_4171541.m_7392724().apply(c_8785082));
    }

    @Override
    public String m_1420017(int i) {
        return "(ap " + this.f_9216886.m_1420017(i + 1) + "\n" + m_4093427(i + 1) + this.f_4171541.m_1420017(i + 1) + "\n" + m_4093427(i) + ")";
    }

    @Override
    public Optional<? extends C_7869828<B>> m_5880700(C_1141128 c_1141128, C_9475358<B> c_9475358) {
        return c_1141128.m_9793668(C_3580359.m_5968275(this.f_9846794, c_9475358), this.f_9216886)
            .map(c_7869828 -> Optional.of(C_9972680.m_6810802((C_7869828<C_0991312<Object, A, B>>)c_7869828, this.f_4171541, this.f_9846794)))
            .orElseGet(
                () -> c_1141128.m_9793668(this.f_9846794, this.f_4171541)
                    .map(c_7869828 -> C_9972680.m_6810802(this.f_9216886, (C_7869828<A>)c_7869828, this.f_9846794))
            );
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_6381892)) {
            return false;
        }

        C_6381892<?, ?> c_6381892 = (C_6381892<?, ?>)object;
        return Objects.equals(this.f_9216886, c_6381892.f_9216886) && Objects.equals(this.f_4171541, c_6381892.f_4171541);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_9216886, this.f_4171541);
    }
}

