package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.util.Utils;

public final class C_78771397<A, B> implements C_33132821<Object, A, B> {
    private final C_50967849<A> f_43356502;
    protected final C_50967849<B> f_28532244;
    private final C_40598989<C_33132821<Object, A, B>> f_55963313;

    public static <A> C_78771397<A, A> m_39388608(C_50967849<A> c_50967849) {
        return m_46506640(c_50967849, c_50967849, C_14737447.m_39427980());
    }

    public C_78771397(C_50967849<A> c_50967849, C_50967849<B> c_509678492, C_40598989<C_33132821<Object, A, B>> c_40598989) {
        this.f_43356502 = c_50967849;
        this.f_28532244 = c_509678492;
        this.f_55963313 = c_40598989;
    }

    public C_50967849<A> m_18281443() {
        return this.f_43356502;
    }

    public C_50967849<B> m_55360476() {
        return this.f_28532244;
    }

    public C_40598989<C_33132821<Object, A, B>> m_03897081() {
        return this.f_55963313;
    }

    public C_50967849<C_33132821<Object, A, B>> m_81023014() {
        return C_17592268.m_37738905(this.f_43356502, this.f_28532244);
    }

    @Override
    public String toString() {
        return "View[" + this.f_55963313 + "," + this.f_28532244 + "]";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_78771397<?, ?> c_78771397 = (C_78771397<?, ?>)object;
            return Objects.equals(this.f_43356502, c_78771397.f_43356502)
                && Objects.equals(this.f_28532244, c_78771397.f_28532244)
                && Objects.equals(this.f_55963313, c_78771397.f_55963313);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_43356502, this.f_28532244, this.f_55963313);
    }

    public Optional<? extends C_78771397<A, B>> m_50467503(C_09727929 c_09727929) {
        return c_09727929.m_37700665(C_17592268.m_37738905(this.f_43356502, this.f_28532244), this.m_03897081())
            .map(c_40598989 -> m_46506640(this.f_43356502, this.f_28532244, (C_40598989<C_33132821<Object, A, B>>)c_40598989));
    }

    public C_78771397<A, B> m_89248177(C_09727929 c_09727929) {
        return Utils.m_35906685(this.m_50467503(c_09727929), this);
    }

    public static <A, B> C_78771397<A, B> m_46506640(C_50967849<A> c_50967849, C_50967849<B> c_509678492, C_40598989<C_33132821<Object, A, B>> c_40598989) {
        return new C_78771397<>(c_50967849, c_509678492, c_40598989);
    }

    public static <A, B> C_78771397<A, B> m_43793311(
        String string, C_50967849<A> c_50967849, C_50967849<B> c_509678492, Function<C_30519644<?>, C_84040674<A, B>> function
    ) {
        return new C_78771397<>(c_50967849, c_509678492, C_14737447.m_17945705(string, function));
    }

    public <C> C_78771397<C, B> m_07623733(C_78771397<C, A> c_78771397) {
        if (Objects.equals(this.m_03897081(), C_14737447.m_39427980())) {
            return new C_78771397<>(c_78771397.m_18281443(), this.m_55360476(), (C_40598989<C_33132821<Object, C, B>>)c_78771397.m_03897081());
        } else {
            return Objects.equals(c_78771397.m_03897081(), C_14737447.m_39427980())
                ? new C_78771397<>(c_78771397.m_18281443(), this.m_55360476(), (C_40598989<C_33132821<Object, C, B>>)this.m_03897081())
                : m_46506640(c_78771397.f_43356502, this.f_28532244, C_14737447.m_04673352(c_78771397.f_28532244, this.m_03897081(), c_78771397.m_03897081()));
        }
    }
}

