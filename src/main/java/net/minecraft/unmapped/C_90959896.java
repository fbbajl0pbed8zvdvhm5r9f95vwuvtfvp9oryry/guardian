package net.minecraft.unmapped;

import com.google.common.reflect.TypeToken;
import java.util.Set;
import net.minecraft.util.datafix.optics.Optic;

public final class C_90959896<A, B> {
    private final Set<TypeToken<? extends Object>> f_02249987;
    private final Optic<?, ?, ?, A, B> f_55761937;

    public C_90959896(Set<TypeToken<? extends Object>> set, Optic<?, ?, ?, A, B> optic) {
        this.f_02249987 = set;
        this.f_55761937 = optic;
    }

    public Set<TypeToken<? extends Object>> m_06670901() {
        return this.f_02249987;
    }

    public Optic<?, ?, ?, A, B> m_81045818() {
        return this.f_55761937;
    }
}

