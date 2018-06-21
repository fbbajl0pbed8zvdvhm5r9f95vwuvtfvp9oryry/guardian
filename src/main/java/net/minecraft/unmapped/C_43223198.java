package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;

public final class C_43223198<A, B> extends C_50967849<C_33132821<Object, A, B>> {
    protected final C_50967849<A> f_51223967;
    protected final C_50967849<B> f_97327422;

    public C_43223198(C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        this.f_51223967 = c_50967849;
        this.f_97327422 = c_509678492;
    }

    @Override
    public C_00455740 m_13396519() {
        throw new UnsupportedOperationException("No template for function types.");
    }

    @Override
    public <T> C_16692459<T, Optional<C_33132821<Object, A, B>>> m_84768565(C_30519644<T> c_30519644, T object) {
        return C_16692459.m_80240729(object, Optional.empty());
    }

    public <T> T m_51422293(C_30519644<T> c_30519644, T object, C_33132821<Object, A, B> c_33132821) {
        return object;
    }

    @Override
    public String toString() {
        return "(" + this.f_51223967 + " -> " + this.f_97327422 + ")";
    }

    @Override
    public boolean m_26727293(Object object, boolean bl) {
        if (!(object instanceof C_43223198)) {
            return false;
        }

        C_43223198<?, ?> c_43223198 = (C_43223198<?, ?>)object;
        return this.f_51223967.m_26727293(c_43223198.f_51223967, bl) && this.f_97327422.m_26727293(c_43223198.f_97327422, bl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_51223967, this.f_97327422);
    }

    public C_50967849<A> m_63711054() {
        return this.f_51223967;
    }

    public C_50967849<B> m_41841070() {
        return this.f_97327422;
    }
}

