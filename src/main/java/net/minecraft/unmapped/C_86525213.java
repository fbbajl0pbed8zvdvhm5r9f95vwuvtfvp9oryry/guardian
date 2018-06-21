package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;
import net.minecraft.util.datafix.optics.Optic;

final class C_86525213<P, Proof, S, T, A, B> extends C_40598989<C_33132821<Object, C_33132821<P, A, B>, C_33132821<P, S, T>>> {
    protected final Optic<? super Proof, S, T, A, B> f_58021877;
    protected final C_79245188<? extends Proof, P> f_39284734;
    protected final C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> f_79740560;

    public C_86525213(Optic<? super Proof, S, T, A, B> optic, C_79245188<? extends Proof, P> c_79245188) {
        this.f_58021877 = optic;
        this.f_39284734 = c_79245188;
        this.f_79740560 = optic.m_00377701(c_79245188);
    }

    @Override
    public String m_78936568(int i) {
        return "Optic[" + this.f_58021877 + "]";
    }

    @Override
    public Function<C_30519644<?>, C_33132821<Object, C_33132821<P, A, B>, C_33132821<P, S, T>>> m_09478259() {
        return c_30519644 -> this.f_79740560;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_86525213<?, ?, ?, ?, ?, ?> c_86525213 = (C_86525213<?, ?, ?, ?, ?, ?>)object;
            return Objects.equals(this.f_58021877, c_86525213.f_58021877) && Objects.equals(this.f_39284734, c_86525213.f_39284734);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_58021877, this.f_39284734);
    }
}

