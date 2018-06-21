package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.IntFunction;
import net.minecraft.util.datafix.optics.Optics;

final class C_28483790<A, B> extends C_40598989<C_33132821<Object, A, B>> {
    private static final Map<C_16692459<C_07618270, C_84002844>, IntFunction<C_14068168<?, ?>>> f_14188297 = Maps.newConcurrentMap();
    private static final Map<C_16692459<IntFunction<C_14068168<?, ?>>, Integer>, C_14068168<?, ?>> f_15313805 = Maps.newConcurrentMap();
    protected final C_38778525.C_10384424<A> f_36229688;
    protected final C_14068168<?, B> f_34396612;
    protected final C_84002844 f_14193951;
    protected final int f_05404287;

    public C_28483790(C_38778525.C_10384424<A> c_10384424, C_14068168<?, B> c_14068168, C_84002844 c_84002844, int i) {
        this.f_36229688 = c_10384424;
        this.f_34396612 = c_14068168;
        this.f_14193951 = c_84002844;
        this.f_05404287 = i;
    }

    private <FB> C_78771397<A, B> m_84895935(C_14068168<?, B> c_14068168, C_14068168<?, FB> c_140681682) {
        return C_07618270.m_30483289(
            c_140681682.m_17381176().m_18281443(),
            c_14068168.m_17381176().m_55360476(),
            C_14737447.m_04673352(
                c_140681682.m_17381176().m_55360476(),
                (C_40598989<C_33132821<Object, FB, B>>)c_14068168.m_17381176().m_03897081(),
                (C_40598989<C_33132821<Object, A, FB>>)c_140681682.m_17381176().m_03897081()
            )
        );
    }

    @Override
    public Function<C_30519644<?>, C_33132821<Object, A, B>> m_09478259() {
        return c_30519644 -> Optics.m_57778263(
            object -> {
                C_07618270 c_07618270 = this.f_36229688.m_29931214();
                IntFunction<C_14068168<?, ?>> intFunction = f_14188297.computeIfAbsent(
                    C_16692459.m_80240729(c_07618270, this.f_14193951),
                    c_16692459 -> c_16692459.m_91473050()
                        .m_38525529()
                        .m_75474130(c_16692459.m_91473050(), c_16692459.m_91473050().m_36021480(c_16692459.m_43755248()))
                );
                C_14068168<?, ?> c_14068168 = f_15313805.computeIfAbsent(
                    C_16692459.m_80240729(intFunction, this.f_05404287), c_16692459 -> c_16692459.m_91473050().apply(c_16692459.m_43755248())
                );
                C_33132821 c_33132821 = this.m_84895935(this.f_34396612, c_14068168).m_03897081().m_09478259().apply(c_30519644);
                return Optics.<A, B>m_12628033(c_33132821).apply(object);
            }
        );
    }

    @Override
    protected String m_78936568(int i) {
        return "fold("
            + this.f_36229688
            + ", "
            + this.f_05404287
            + ", \n"
            + m_51625652(i + 1)
            + this.f_34396612.m_17381176().m_03897081().m_78936568(i + 1)
            + "\n"
            + m_51625652(i)
            + ")";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_28483790<?, ?> c_28483790 = (C_28483790<?, ?>)object;
            return Objects.equals(this.f_36229688, c_28483790.f_36229688) && Objects.equals(this.f_14193951, c_28483790.f_14193951);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_36229688, this.f_14193951);
    }
}

