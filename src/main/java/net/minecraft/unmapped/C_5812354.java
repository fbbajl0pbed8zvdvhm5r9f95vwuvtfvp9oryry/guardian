package net.minecraft.unmapped;

import com.google.common.reflect.TypeToken;
import java.util.Set;
import net.minecraft.util.datafix.optics.Optic;

public final class C_5812354<A, B> {
    private final Set<TypeToken<? extends Object>> f_9113695;
    private final Optic<?, ?, ?, A, B> f_3609551;

    public C_5812354(Set<TypeToken<? extends Object>> set, Optic<?, ?, ?, A, B> optic) {
        this.f_9113695 = set;
        this.f_3609551 = optic;
    }

    public Set<TypeToken<? extends Object>> m_2788362() {
        return this.f_9113695;
    }

    public Optic<?, ?, ?, A, B> m_8946935() {
        return this.f_3609551;
    }
}

