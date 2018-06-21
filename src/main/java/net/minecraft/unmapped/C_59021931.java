package net.minecraft.unmapped;

import java.util.Optional;

public final class C_59021931 extends C_87730211.C_70949897<Integer> {
    @Override
    public <T> C_16692459<T, Optional<Integer>> m_84768565(C_30519644<T> c_30519644, T object) {
        return c_30519644.m_98194468(object)
            .map(number -> C_16692459.m_80240729(c_30519644.m_91957396(), Optional.of(number.intValue())))
            .orElseGet(() -> C_16692459.m_80240729(object, Optional.empty()));
    }

    public <T> T m_25434979(C_30519644<T> c_30519644, T object, Integer integer) {
        return c_30519644.m_38870953(integer);
    }

    @Override
    public String toString() {
        return "Int";
    }
}

