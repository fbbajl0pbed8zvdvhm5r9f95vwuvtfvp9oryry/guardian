package net.minecraft.unmapped;

import java.util.Optional;

public final class C_40883618 extends C_87730211.C_70949897<String> {
    @Override
    public <T> C_16692459<T, Optional<String>> m_84768565(C_30519644<T> c_30519644, T object) {
        return c_30519644.m_61796767(object)
            .map(string -> C_16692459.m_80240729(c_30519644.m_91957396(), Optional.of(string)))
            .orElseGet(() -> C_16692459.m_80240729(object, Optional.empty()));
    }

    public <T> T m_90906052(C_30519644<T> c_30519644, T object, String string) {
        return c_30519644.m_67888972(string);
    }

    @Override
    public String toString() {
        return "String";
    }
}

