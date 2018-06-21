package net.minecraft.unmapped;

import java.util.Optional;

public final class C_68070533 extends C_87730211.C_70949897<Short> {
    @Override
    public <T> C_16692459<T, Optional<Short>> m_84768565(C_30519644<T> c_30519644, T object) {
        return c_30519644.m_98194468(object)
            .map(number -> C_16692459.m_80240729(c_30519644.m_91957396(), Optional.of(number.shortValue())))
            .orElseGet(() -> C_16692459.m_80240729(object, Optional.empty()));
    }

    public <T> T m_79960236(C_30519644<T> c_30519644, T object, Short short_) {
        return c_30519644.m_55357514(short_);
    }

    @Override
    public String toString() {
        return "Short";
    }
}

