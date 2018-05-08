package net.minecraft.unmapped;

import java.util.Objects;

final class C_7148833<A, B> extends C_5719646<A, B> {
    private final String f_9157173;
    protected final C_7644056<A, B> f_0717598;

    C_7148833(String string, C_7644056<A, B> c_7644056) {
        this.f_9157173 = string;
        this.f_0717598 = c_7644056;
    }

    @Override
    public B m_7879868(A object) {
        return this.f_0717598.apply(object);
    }

    @Override
    public C_7644056<A, B> m_7134918() {
        return this.f_0717598;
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

