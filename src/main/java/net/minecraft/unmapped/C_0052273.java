package net.minecraft.unmapped;

import java.util.Objects;

final class C_0052273<A> extends C_5719646<A, A> {
    protected final C_9978253.C_5636018<A> f_5880423;

    public C_0052273(C_9978253.C_5636018<A> c_5636018) {
        this.f_5880423 = c_5636018;
    }

    @Override
    A m_7879868(C_8785082<?> c_8785082, A object) {
        return object;
    }

    @Override
    protected String m_1420017(int i) {
        return "In[" + this.f_5880423 + "]";
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof C_0052273 && Objects.equals(this.f_5880423, ((C_0052273)object).f_5880423);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_5880423);
    }
}

