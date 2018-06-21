package net.minecraft.unmapped;

import java.util.Optional;

public final class C_8153027 extends C_1104079.C_7194046<C_4633796> {
    @Override
    public <T> C_3327223<T, Optional<C_4633796>> m_8207017(C_8785082<T> c_8785082, T object) {
        return C_3327223.m_4516495(object, this.m_3233261(c_8785082));
    }

    public <T> T m_7349089(C_8785082<T> c_8785082, T object, C_4633796 c_4633796) {
        return object;
    }

    @Override
    public String toString() {
        return "NilDrop";
    }

    @Override
    public Optional<C_4633796> m_3233261(C_8785082<?> c_8785082) {
        return Optional.of(C_4633796.f_7753032);
    }
}

