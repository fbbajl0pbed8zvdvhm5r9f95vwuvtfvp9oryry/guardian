package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.util.datafix.optics.Optics;

final class C_58746328<A, B> extends C_40598989<B> {
    protected final C_40598989<C_33132821<Object, A, B>> f_85219135;
    protected final C_40598989<A> f_74900020;
    protected final C_50967849<A> f_89096698;

    public C_58746328(C_40598989<C_33132821<Object, A, B>> c_40598989, C_40598989<A> c_405989892, C_50967849<A> c_50967849) {
        this.f_85219135 = c_40598989;
        this.f_74900020 = c_405989892;
        this.f_89096698 = c_50967849;
    }

    @Override
    public Function<C_30519644<?>, B> m_09478259() {
        return c_30519644 -> Optics.m_12628033(this.f_85219135.m_09478259().apply(c_30519644)).apply(this.f_74900020.m_09478259().apply(c_30519644));
    }

    @Override
    public String m_78936568(int i) {
        return "(ap " + this.f_85219135.m_78936568(i + 1) + "\n" + m_51625652(i + 1) + this.f_74900020.m_78936568(i + 1) + "\n" + m_51625652(i) + ")";
    }

    @Override
    public Optional<? extends C_40598989<B>> m_79763336(C_09727929 c_09727929, C_50967849<B> c_50967849) {
        return c_09727929.m_37700665(C_17592268.m_37738905(this.f_89096698, c_50967849), this.f_85219135)
            .map(c_40598989 -> Optional.of(C_14737447.m_11802624((C_40598989<C_33132821<Object, A, B>>)c_40598989, this.f_74900020, this.f_89096698)))
            .orElseGet(
                () -> c_09727929.m_37700665(this.f_89096698, this.f_74900020)
                    .map(c_40598989 -> C_14737447.m_11802624(this.f_85219135, (C_40598989<A>)c_40598989, this.f_89096698))
            );
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_58746328)) {
            return false;
        }

        C_58746328<?, ?> c_58746328 = (C_58746328<?, ?>)object;
        return Objects.equals(this.f_85219135, c_58746328.f_85219135) && Objects.equals(this.f_74900020, c_58746328.f_74900020);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_85219135, this.f_74900020);
    }
}

