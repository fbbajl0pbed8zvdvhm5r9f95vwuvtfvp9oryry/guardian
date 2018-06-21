package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;

public final class C_1052491<A, B> extends C_9475358<C_0991312<Object, A, B>> {
    protected final C_9475358<A> f_4682252;
    protected final C_9475358<B> f_0237781;

    public C_1052491(C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        this.f_4682252 = c_9475358;
        this.f_0237781 = c_94753582;
    }

    @Override
    public C_4932706 m_3750427() {
        throw new UnsupportedOperationException("No template for function types.");
    }

    @Override
    public <T> C_3327223<T, Optional<C_0991312<Object, A, B>>> m_8207017(C_8785082<T> c_8785082, T object) {
        return C_3327223.m_4516495(object, Optional.empty());
    }

    public <T> T m_7349089(C_8785082<T> c_8785082, T object, C_0991312<Object, A, B> c_0991312) {
        return object;
    }

    @Override
    public String toString() {
        return "(" + this.f_4682252 + " -> " + this.f_0237781 + ")";
    }

    @Override
    public boolean m_4705506(Object object, boolean bl) {
        if (!(object instanceof C_1052491)) {
            return false;
        }

        C_1052491<?, ?> c_1052491 = (C_1052491<?, ?>)object;
        return this.f_4682252.m_4705506(c_1052491.f_4682252, bl) && this.f_0237781.m_4705506(c_1052491.f_0237781, bl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_4682252, this.f_0237781);
    }

    public C_9475358<A> m_3474347() {
        return this.f_4682252;
    }

    public C_9475358<B> m_0268561() {
        return this.f_0237781;
    }
}

