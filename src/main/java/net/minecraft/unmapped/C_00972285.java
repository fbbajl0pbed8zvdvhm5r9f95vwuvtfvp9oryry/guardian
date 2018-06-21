package net.minecraft.unmapped;

import java.util.Optional;

public final class C_00972285 extends C_87730211.C_70949897<Boolean> {
    @Override
    public <T> C_16692459<T, Optional<Boolean>> m_84768565(C_30519644<T> c_30519644, T object) {
        return c_30519644.m_98194468(object)
            .map(number -> C_16692459.m_80240729(c_30519644.m_91957396(), Optional.of(number.intValue() != 0)))
            .orElseGet(() -> C_16692459.m_80240729(object, Optional.empty()));
    }

    public <T> T m_89240508(C_30519644<T> c_30519644, T object, Boolean boolean_) {
        return c_30519644.m_36707132(boolean_);
    }

    @Override
    public String toString() {
        return "Bool";
    }
}

