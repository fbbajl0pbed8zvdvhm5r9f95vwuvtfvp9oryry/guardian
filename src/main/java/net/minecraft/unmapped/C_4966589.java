package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.IntFunction;
import net.minecraft.util.datafix.optics.Optics;

final class C_4966589<A, B> extends C_7869828<C_0991312<Object, A, B>> {
    private static final Map<C_3327223<C_2647136, C_2174296>, IntFunction<C_6024409<?, ?>>> f_2605979 = Maps.newConcurrentMap();
    private static final Map<C_3327223<IntFunction<C_6024409<?, ?>>, Integer>, C_6024409<?, ?>> f_9860156 = Maps.newConcurrentMap();
    protected final C_9978253.C_5636018<A> f_2569669;
    protected final C_6024409<?, B> f_4264787;
    protected final C_2174296 f_6250351;
    protected final int f_2185797;

    public C_4966589(C_9978253.C_5636018<A> c_5636018, C_6024409<?, B> c_6024409, C_2174296 c_2174296, int i) {
        this.f_2569669 = c_5636018;
        this.f_4264787 = c_6024409;
        this.f_6250351 = c_2174296;
        this.f_2185797 = i;
    }

    private <FB> C_2344460<A, B> m_1806016(C_6024409<?, B> c_6024409, C_6024409<?, FB> c_60244092) {
        return C_2647136.m_8616600(
            c_60244092.m_3758623().m_5056772(),
            c_6024409.m_3758623().m_5158306(),
            C_9972680.m_1561507(
                c_60244092.m_3758623().m_5158306(),
                (C_7869828<C_0991312<Object, FB, B>>)c_6024409.m_3758623().m_7649838(),
                (C_7869828<C_0991312<Object, A, FB>>)c_60244092.m_3758623().m_7649838()
            )
        );
    }

    @Override
    public Function<C_8785082<?>, C_0991312<Object, A, B>> m_7392724() {
        return c_8785082 -> Optics.m_9536761(
            object -> {
                C_2647136 c_2647136 = this.f_2569669.m_9652614();
                IntFunction<C_6024409<?, ?>> intFunction = f_2605979.computeIfAbsent(
                    C_3327223.m_4516495(c_2647136, this.f_6250351),
                    c_3327223 -> c_3327223.m_1278000().m_1420561().m_4562459(c_3327223.m_1278000(), c_3327223.m_1278000().m_8250864(c_3327223.m_2074969()))
                );
                C_6024409<?, ?> c_6024409 = f_9860156.computeIfAbsent(
                    C_3327223.m_4516495(intFunction, this.f_2185797), c_3327223 -> c_3327223.m_1278000().apply(c_3327223.m_2074969())
                );
                C_0991312 c_0991312 = this.m_1806016(this.f_4264787, c_6024409).m_7649838().m_7392724().apply(c_8785082);
                return Optics.<A, B>m_1666121(c_0991312).apply(object);
            }
        );
    }

    @Override
    protected String m_1420017(int i) {
        return "fold("
            + this.f_2569669
            + ", "
            + this.f_2185797
            + ", \n"
            + m_4093427(i + 1)
            + this.f_4264787.m_3758623().m_7649838().m_1420017(i + 1)
            + "\n"
            + m_4093427(i)
            + ")";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_4966589<?, ?> c_4966589 = (C_4966589<?, ?>)object;
            return Objects.equals(this.f_2569669, c_4966589.f_2569669) && Objects.equals(this.f_6250351, c_4966589.f_6250351);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_2569669, this.f_6250351);
    }
}

