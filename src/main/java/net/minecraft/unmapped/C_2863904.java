package net.minecraft.unmapped;

import java.util.Optional;

public final class C_2863904 extends C_1104079.C_7194046<Byte> {
    @Override
    public <T> C_3327223<T, Optional<Byte>> m_8207017(C_8785082<T> c_8785082, T object) {
        return c_8785082.m_9120380(object)
            .map(number -> C_3327223.m_4516495(c_8785082.m_9182428(), Optional.of(number.byteValue())))
            .orElseGet(() -> C_3327223.m_4516495(object, Optional.empty()));
    }

    public <T> T m_7349089(C_8785082<T> c_8785082, T object, Byte byte_) {
        return c_8785082.m_6792765(byte_);
    }

    @Override
    public String toString() {
        return "Byte";
    }
}

