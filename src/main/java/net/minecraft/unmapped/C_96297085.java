package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.datafix.optics.Optics;

final class C_96297085<A, B, C> extends C_01534351<A, C> {
    protected final C_50967849<B> f_19976541;
    protected final C_40598989<C_33132821<Object, B, C>> f_82470792;
    protected final C_40598989<C_33132821<Object, A, B>> f_01653912;

    public C_96297085(C_50967849<B> c_50967849, C_40598989<C_33132821<Object, B, C>> c_40598989, C_40598989<C_33132821<Object, A, B>> c_405989892) {
        this.f_19976541 = c_50967849;
        this.f_82470792 = c_40598989;
        this.f_01653912 = c_405989892;
    }

    @Override
    public C m_86291040(C_30519644<?> c_30519644, A object) {
        return Optics.m_12628033(this.f_82470792.m_09478259().apply(c_30519644))
            .apply(Optics.m_12628033(this.f_01653912.m_09478259().apply(c_30519644)).apply(object));
    }

    @Override
    public String m_78936568(int i) {
        return "(\n"
            + m_51625652(i + 1)
            + this.f_82470792.m_78936568(i + 1)
            + "\n"
            + m_51625652(i + 1)
            + "◦\n"
            + m_51625652(i + 1)
            + this.f_01653912.m_78936568(i + 1)
            + "\n"
            + m_51625652(i)
            + ")";
    }

    @Override
    public Optional<? extends C_40598989<C_33132821<Object, A, C>>> m_79763336(C_09727929 c_09727929, C_50967849<C_33132821<Object, A, C>> c_50967849) {
        C_43223198<A, C> c_43223198 = (C_43223198<A, C>)c_50967849;
        return c_09727929.m_37700665(C_17592268.m_37738905(this.f_19976541, c_43223198.m_41841070()), this.f_82470792)
            .map(c_40598989 -> Optional.of(C_14737447.m_04673352(this.f_19976541, (C_40598989<C_33132821<Object, B, C>>)c_40598989, this.f_01653912)))
            .orElseGet(
                () -> c_09727929.m_37700665(C_17592268.m_37738905(c_43223198.m_63711054(), this.f_19976541), this.f_01653912)
                    .map(c_40598989 -> C_14737447.m_04673352(this.f_19976541, this.f_82470792, (C_40598989<C_33132821<Object, A, B>>)c_40598989))
            );
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_96297085<?, ?, ?> c_96297085 = (C_96297085<?, ?, ?>)object;
            return Objects.equals(this.f_82470792, c_96297085.f_82470792) && Objects.equals(this.f_01653912, c_96297085.f_01653912);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_82470792, this.f_01653912);
    }
}

