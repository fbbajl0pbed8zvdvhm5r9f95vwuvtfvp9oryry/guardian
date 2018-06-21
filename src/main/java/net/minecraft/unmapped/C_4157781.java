package net.minecraft.unmapped;

import java.util.Optional;

public final class C_4157781 extends C_1104079.C_7194046<Short> {
    @Override
    public <T> C_3327223<T, Optional<Short>> m_8207017(C_8785082<T> c_8785082, T object) {
        return c_8785082.m_9120380(object)
            .map(number -> C_3327223.m_4516495(c_8785082.m_9182428(), Optional.of(number.shortValue())))
            .orElseGet(() -> C_3327223.m_4516495(object, Optional.empty()));
    }

    public <T> T m_7349089(C_8785082<T> c_8785082, T object, Short short_) {
        return c_8785082.m_9845701(short_);
    }

    @Override
    public String toString() {
        return "Short";
    }
}

