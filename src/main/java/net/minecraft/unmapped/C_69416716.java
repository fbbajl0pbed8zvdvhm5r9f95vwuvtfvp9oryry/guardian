package net.minecraft.unmapped;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class C_69416716 implements C_84002844 {
    private final String f_63494407;
    private final List<C_14068168<?, ?>> f_64308942;

    public C_69416716(String string, List<C_14068168<?, ?>> list) {
        this.f_63494407 = string;
        this.f_64308942 = list;
    }

    @Override
    public C_14068168<?, ?> m_30272143(int i) {
        return this.f_64308942.get(i);
    }

    @Override
    public String toString() {
        return "Algebra["
            + this.f_63494407
            + ", "
            + this.f_64308942.stream().map(c_14068168 -> c_14068168.m_17381176().m_03897081().toString()).collect(Collectors.joining(", "))
            + "]";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_69416716)) {
            return false;
        }

        C_69416716 c_69416716 = (C_69416716)object;
        return Objects.equals(this.f_64308942, c_69416716.f_64308942);
    }

    @Override
    public int hashCode() {
        return this.f_64308942.hashCode();
    }
}

