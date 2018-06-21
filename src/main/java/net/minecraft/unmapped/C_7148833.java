package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;

final class C_7148833<A, B> extends C_5719646<A, B> {
    private final String f_9157173;
    protected final Function<C_8785082<?>, C_7644056<A, B>> f_0717598;

    C_7148833(String string, Function<C_8785082<?>, C_7644056<A, B>> function) {
        this.f_9157173 = string;
        this.f_0717598 = function;
    }

    @Override
    public B m_7879868(C_8785082<?> c_8785082, A object) {
        return this.f_0717598.apply(c_8785082).apply(object);
    }

    @Override
    public Function<C_8785082<?>, C_0991312<Object, A, B>> m_7392724() {
        return this.f_0717598::apply;
    }

    @Override
    public String m_1420017(int i) {
        return "fun[" + this.f_9157173 + "]";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_7148833<?, ?> c_7148833 = (C_7148833<?, ?>)object;
            return Objects.equals(this.f_0717598, c_7148833.f_0717598);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_0717598);
    }
}

