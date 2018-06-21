package net.minecraft.unmapped;

import java.util.Optional;

public final class C_81330223 extends C_87730211.C_70949897<C_45786599> {
    @Override
    public <T> C_16692459<T, Optional<C_45786599>> m_84768565(C_30519644<T> c_30519644, T object) {
        return C_16692459.m_80240729(object, this.m_96014641(c_30519644));
    }

    public <T> T m_43168092(C_30519644<T> c_30519644, T object, C_45786599 c_45786599) {
        return object;
    }

    @Override
    public String toString() {
        return "NilDrop";
    }

    @Override
    public Optional<C_45786599> m_96014641(C_30519644<?> c_30519644) {
        return Optional.of(C_45786599.INSTANCE);
    }
}

