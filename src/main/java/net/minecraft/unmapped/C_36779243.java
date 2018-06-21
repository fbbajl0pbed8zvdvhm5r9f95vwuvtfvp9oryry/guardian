package net.minecraft.unmapped;

import java.util.Optional;

public final class C_36779243 extends C_87730211.C_70949897<Byte> {
    @Override
    public <T> C_16692459<T, Optional<Byte>> m_84768565(C_30519644<T> c_30519644, T object) {
        return c_30519644.m_98194468(object)
            .map(number -> C_16692459.m_80240729(c_30519644.m_91957396(), Optional.of(number.byteValue())))
            .orElseGet(() -> C_16692459.m_80240729(object, Optional.empty()));
    }

    public <T> T m_76160180(C_30519644<T> c_30519644, T object, Byte byte_) {
        return c_30519644.m_52134451(byte_);
    }

    @Override
    public String toString() {
        return "Byte";
    }
}

