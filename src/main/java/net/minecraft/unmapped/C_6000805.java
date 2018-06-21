package net.minecraft.unmapped;

import java.util.Optional;

public final class C_6000805 extends C_1104079.C_7194046<C_8215692<?>> {
    @Override
    public <T> C_3327223<T, Optional<C_8215692<?>>> m_8207017(C_8785082<T> c_8785082, T object) {
        return C_3327223.m_4516495(c_8785082.m_9182428(), Optional.of(new C_8215692<>(c_8785082, object)));
    }

    public <T> T m_7349089(C_8785082<T> c_8785082, T object, C_8215692<?> c_8215692) {
        return c_8785082.m_9153651(c_8215692.m_1835348(c_8785082), object);
    }

    @Override
    public String toString() {
        return "NilSave";
    }

    @Override
    public Optional<C_8215692<?>> m_3233261(C_8785082<?> c_8785082) {
        return Optional.of(new C_8215692<>(c_8785082));
    }
}

