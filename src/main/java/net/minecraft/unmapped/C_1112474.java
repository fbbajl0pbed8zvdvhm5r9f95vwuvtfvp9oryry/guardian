package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;
import net.minecraft.util.datafix.optics.Optic;

final class C_1112474<P, Proof, S, T, A, B> extends C_7869828<C_0991312<Object, C_0991312<P, A, B>, C_0991312<P, S, T>>> {
    protected final Optic<? super Proof, S, T, A, B> f_7127851;
    protected final C_5938125<? extends Proof, P> f_8288672;
    protected final C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> f_1590128;

    public C_1112474(Optic<? super Proof, S, T, A, B> optic, C_5938125<? extends Proof, P> c_5938125) {
        this.f_7127851 = optic;
        this.f_8288672 = c_5938125;
        this.f_1590128 = optic.eval(c_5938125);
    }

    @Override
    public String m_1420017(int i) {
        return "Optic[" + this.f_7127851 + "]";
    }

    @Override
    public Function<C_8785082<?>, C_0991312<Object, C_0991312<P, A, B>, C_0991312<P, S, T>>> m_7392724() {
        return c_8785082 -> this.f_1590128;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_1112474<?, ?, ?, ?, ?, ?> c_1112474 = (C_1112474<?, ?, ?, ?, ?, ?>)object;
            return Objects.equals(this.f_7127851, c_1112474.f_7127851) && Objects.equals(this.f_8288672, c_1112474.f_8288672);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_7127851, this.f_8288672);
    }
}

