package net.minecraft.unmapped;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class C_4479128 implements C_2174296 {
    private final String f_7289532;
    private final List<C_6024409<?, ?>> f_4636697;

    public C_4479128(String string, List<C_6024409<?, ?>> list) {
        this.f_7289532 = string;
        this.f_4636697 = list;
    }

    @Override
    public C_6024409<?, ?> m_9321479(int i) {
        return this.f_4636697.get(i);
    }

    @Override
    public String toString() {
        return "Algebra["
            + this.f_7289532
            + ", "
            + this.f_4636697.stream().map(c_6024409 -> c_6024409.m_3758623().m_7649838().toString()).collect(Collectors.joining(", "))
            + "]";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_4479128)) {
            return false;
        }

        C_4479128 c_4479128 = (C_4479128)object;
        return Objects.equals(this.f_4636697, c_4479128.f_4636697);
    }

    @Override
    public int hashCode() {
        return this.f_4636697.hashCode();
    }
}

