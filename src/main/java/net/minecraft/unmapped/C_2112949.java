package net.minecraft.unmapped;

import java.util.Optional;

public final class C_2112949 extends C_1104079.C_7194046<String> {
    @Override
    public <T> C_3327223<T, Optional<String>> m_8207017(C_8785082<T> c_8785082, T object) {
        return c_8785082.m_2081494(object)
            .map(string -> C_3327223.m_4516495(c_8785082.m_9182428(), Optional.of(C_2367458.m_3583339(string))))
            .orElseGet(() -> C_3327223.m_4516495(object, Optional.empty()));
    }

    public <T> T m_7349089(C_8785082<T> c_8785082, T object, String string) {
        return c_8785082.m_2177288(string);
    }

    @Override
    public String toString() {
        return "NamespacedString";
    }
}

