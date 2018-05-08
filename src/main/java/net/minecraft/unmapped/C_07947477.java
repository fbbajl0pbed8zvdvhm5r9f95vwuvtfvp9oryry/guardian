package net.minecraft.unmapped;

import java.util.Objects;

final class C_07947477<A, B> extends C_01534351<A, B> {
    private final String f_74566089;
    protected final C_84040674<A, B> f_33200452;

    C_07947477(String string, C_84040674<A, B> c_84040674) {
        this.f_74566089 = string;
        this.f_33200452 = c_84040674;
    }

    @Override
    public B m_86291040(A object) {
        return this.f_33200452.apply(object);
    }

    @Override
    public C_84040674<A, B> m_92289826() {
        return this.f_33200452;
    }

    @Override
    public String m_78936568(int i) {
        return "fun[" + this.f_74566089 + "]";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_07947477<?, ?> c_07947477 = (C_07947477<?, ?>)object;
            return Objects.equals(this.f_33200452, c_07947477.f_33200452);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_33200452);
    }
}

