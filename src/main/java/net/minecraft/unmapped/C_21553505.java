package net.minecraft.unmapped;

import java.util.Optional;

public final class C_21553505 extends C_87730211.C_70949897<C_22499196<?>> {
    @Override
    public <T> C_16692459<T, Optional<C_22499196<?>>> m_84768565(C_30519644<T> c_30519644, T object) {
        return C_16692459.m_80240729(c_30519644.m_91957396(), Optional.of(new C_22499196<>(c_30519644, object)));
    }

    public <T> T m_19638780(C_30519644<T> c_30519644, T object, C_22499196<?> c_22499196) {
        return c_30519644.m_34905734(c_22499196.m_97642069(c_30519644), object);
    }

    @Override
    public String toString() {
        return "NilSave";
    }

    @Override
    public Optional<C_22499196<?>> m_96014641(C_30519644<?> c_30519644) {
        return Optional.of(new C_22499196<>(c_30519644));
    }
}

