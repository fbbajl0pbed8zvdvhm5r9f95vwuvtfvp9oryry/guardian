package net.minecraft.unmapped;

import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;

public abstract class C_40598989<T> {
    private boolean f_75727441;
    @Nullable
    private Function<C_30519644<?>, T> f_71130908;

    public Function<C_30519644<?>, T> m_19435465() {
        if (!this.f_75727441) {
            this.f_75727441 = true;
            this.f_71130908 = this.m_09478259();
        }

        return this.f_71130908;
    }

    public abstract Function<C_30519644<?>, T> m_09478259();

    Optional<? extends C_40598989<T>> m_79763336(C_09727929 c_09727929, C_50967849<T> c_50967849) {
        return Optional.empty();
    }

    @Override
    public final String toString() {
        return this.m_78936568(0);
    }

    protected static String m_51625652(int i) {
        return StringUtils.repeat("  ", i);
    }

    protected abstract String m_78936568(int i);
}

