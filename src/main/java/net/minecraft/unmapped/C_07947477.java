package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;

final class C_07947477<A, B> extends C_01534351<A, B> {
    private final String f_74566089;
    protected final Function<C_30519644<?>, C_84040674<A, B>> f_33200452;

    C_07947477(String string, Function<C_30519644<?>, C_84040674<A, B>> function) {
        this.f_74566089 = string;
        this.f_33200452 = function;
    }

    @Override
    public B m_86291040(C_30519644<?> c_30519644, A object) {
        return this.f_33200452.apply(c_30519644).apply(object);
    }

    @Override
    public Function<C_30519644<?>, C_33132821<Object, A, B>> m_09478259() {
        return this.f_33200452::apply;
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

