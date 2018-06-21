package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.datafix.optics.Optics;

final class C_3623414<A, B, C> extends C_5719646<A, C> {
    protected final C_9475358<B> f_6811561;
    protected final C_7869828<C_0991312<Object, B, C>> f_8700902;
    protected final C_7869828<C_0991312<Object, A, B>> f_9930783;

    public C_3623414(C_9475358<B> c_9475358, C_7869828<C_0991312<Object, B, C>> c_7869828, C_7869828<C_0991312<Object, A, B>> c_78698282) {
        this.f_6811561 = c_9475358;
        this.f_8700902 = c_7869828;
        this.f_9930783 = c_78698282;
    }

    @Override
    public C m_7879868(C_8785082<?> c_8785082, A object) {
        return Optics.m_1666121(this.f_8700902.m_7392724().apply(c_8785082)).apply(Optics.m_1666121(this.f_9930783.m_7392724().apply(c_8785082)).apply(object));
    }

    @Override
    public String m_1420017(int i) {
        return "(\n"
            + m_4093427(i + 1)
            + this.f_8700902.m_1420017(i + 1)
            + "\n"
            + m_4093427(i + 1)
            + "◦\n"
            + m_4093427(i + 1)
            + this.f_9930783.m_1420017(i + 1)
            + "\n"
            + m_4093427(i)
            + ")";
    }

    @Override
    public Optional<? extends C_7869828<C_0991312<Object, A, C>>> m_5880700(C_1141128 c_1141128, C_9475358<C_0991312<Object, A, C>> c_9475358) {
        C_1052491<A, C> c_1052491 = (C_1052491<A, C>)c_9475358;
        return c_1141128.m_9793668(C_3580359.m_5968275(this.f_6811561, c_1052491.m_0268561()), this.f_8700902)
            .map(c_7869828 -> Optional.of(C_9972680.m_1561507(this.f_6811561, (C_7869828<C_0991312<Object, B, C>>)c_7869828, this.f_9930783)))
            .orElseGet(
                () -> c_1141128.m_9793668(C_3580359.m_5968275(c_1052491.m_3474347(), this.f_6811561), this.f_9930783)
                    .map(c_7869828 -> C_9972680.m_1561507(this.f_6811561, this.f_8700902, (C_7869828<C_0991312<Object, A, B>>)c_7869828))
            );
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_3623414<?, ?, ?> c_3623414 = (C_3623414<?, ?, ?>)object;
            return Objects.equals(this.f_8700902, c_3623414.f_8700902) && Objects.equals(this.f_9930783, c_3623414.f_9930783);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_8700902, this.f_9930783);
    }
}

