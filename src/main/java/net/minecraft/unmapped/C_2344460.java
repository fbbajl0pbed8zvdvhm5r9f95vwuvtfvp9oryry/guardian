package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.util.Utils;

public final class C_2344460<A, B> implements C_0991312<Object, A, B> {
    private final C_9475358<A> f_2207114;
    protected final C_9475358<B> f_9173713;
    private final C_7869828<C_0991312<Object, A, B>> f_2057724;

    public static <A> C_2344460<A, A> m_0056011(C_9475358<A> c_9475358) {
        return m_9013576(c_9475358, c_9475358, C_9972680.m_9652410());
    }

    public C_2344460(C_9475358<A> c_9475358, C_9475358<B> c_94753582, C_7869828<C_0991312<Object, A, B>> c_7869828) {
        this.f_2207114 = c_9475358;
        this.f_9173713 = c_94753582;
        this.f_2057724 = c_7869828;
    }

    public C_9475358<A> m_5056772() {
        return this.f_2207114;
    }

    public C_9475358<B> m_5158306() {
        return this.f_9173713;
    }

    public C_7869828<C_0991312<Object, A, B>> m_7649838() {
        return this.f_2057724;
    }

    public C_9475358<C_0991312<Object, A, B>> m_6765976() {
        return C_3580359.m_5968275(this.f_2207114, this.f_9173713);
    }

    @Override
    public String toString() {
        return "View[" + this.f_2057724 + "," + this.f_9173713 + "]";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_2344460<?, ?> c_2344460 = (C_2344460<?, ?>)object;
            return Objects.equals(this.f_2207114, c_2344460.f_2207114)
                && Objects.equals(this.f_9173713, c_2344460.f_9173713)
                && Objects.equals(this.f_2057724, c_2344460.f_2057724);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_2207114, this.f_9173713, this.f_2057724);
    }

    public Optional<? extends C_2344460<A, B>> m_3751645(C_1141128 c_1141128) {
        return c_1141128.m_9793668(C_3580359.m_5968275(this.f_2207114, this.f_9173713), this.m_7649838())
            .map(c_7869828 -> m_9013576(this.f_2207114, this.f_9173713, (C_7869828<C_0991312<Object, A, B>>)c_7869828));
    }

    public C_2344460<A, B> m_2346234(C_1141128 c_1141128) {
        return Utils.m_3498235(this.m_3751645(c_1141128), this);
    }

    public static <A, B> C_2344460<A, B> m_9013576(C_9475358<A> c_9475358, C_9475358<B> c_94753582, C_7869828<C_0991312<Object, A, B>> c_7869828) {
        return new C_2344460<>(c_9475358, c_94753582, c_7869828);
    }

    public static <A, B> C_2344460<A, B> m_3366523(
        String string, C_9475358<A> c_9475358, C_9475358<B> c_94753582, Function<C_8785082<?>, C_7644056<A, B>> function
    ) {
        return new C_2344460<>(c_9475358, c_94753582, C_9972680.m_0236570(string, function));
    }

    public <C> C_2344460<C, B> m_1025983(C_2344460<C, A> c_2344460) {
        if (Objects.equals(this.m_7649838(), C_9972680.m_9652410())) {
            return new C_2344460<>(c_2344460.m_5056772(), this.m_5158306(), (C_7869828<C_0991312<Object, C, B>>)c_2344460.m_7649838());
        } else {
            return Objects.equals(c_2344460.m_7649838(), C_9972680.m_9652410())
                ? new C_2344460<>(c_2344460.m_5056772(), this.m_5158306(), (C_7869828<C_0991312<Object, C, B>>)this.m_7649838())
                : m_9013576(c_2344460.f_2207114, this.f_9173713, C_9972680.m_1561507(c_2344460.f_9173713, this.m_7649838(), c_2344460.m_7649838()));
        }
    }
}

