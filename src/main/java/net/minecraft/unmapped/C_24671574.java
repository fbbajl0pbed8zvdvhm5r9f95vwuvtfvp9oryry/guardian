package net.minecraft.unmapped;

import java.util.Optional;

public final class C_24671574 extends C_87730211.C_70949897<Float> {
    @Override
    public <T> C_16692459<T, Optional<Float>> m_84768565(C_30519644<T> c_30519644, T object) {
        return c_30519644.m_98194468(object)
            .map(number -> C_16692459.m_80240729(c_30519644.m_91957396(), Optional.of(number.floatValue())))
            .orElseGet(() -> C_16692459.m_80240729(object, Optional.empty()));
    }

    public <T> T m_49721782(C_30519644<T> c_30519644, T object, Float float_) {
        return c_30519644.m_05134359(float_);
    }

    @Override
    public String toString() {
        return "Float";
    }
}

