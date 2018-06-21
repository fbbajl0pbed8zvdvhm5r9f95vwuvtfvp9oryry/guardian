package net.minecraft.unmapped;

import java.util.Objects;

final class C_09761445<A> extends C_01534351<A, A> {
    protected final C_38778525.C_10384424<A> f_19295044;

    public C_09761445(C_38778525.C_10384424<A> c_10384424) {
        this.f_19295044 = c_10384424;
    }

    @Override
    A m_86291040(C_30519644<?> c_30519644, A object) {
        return object;
    }

    @Override
    protected String m_78936568(int i) {
        return "In[" + this.f_19295044 + "]";
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof C_09761445 && Objects.equals(this.f_19295044, ((C_09761445)object).f_19295044);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_19295044);
    }
}

