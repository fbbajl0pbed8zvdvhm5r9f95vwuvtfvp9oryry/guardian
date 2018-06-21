package net.minecraft.unmapped;

import java.util.BitSet;
import java.util.Objects;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.util.datafix.optics.Optics;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class C_2182729 {
    private static final Logger f_3747226 = LogManager.getLogger();
    private final C_2367458 f_1026263;
    private final boolean f_5567193;
    @Nullable
    private C_6383824 f_0275551;

    public C_2182729(C_2367458 c_2367458, boolean bl) {
        this.f_1026263 = c_2367458;
        this.f_5567193 = bl;
    }

    protected <A> C_6383824 m_3175980(String string, C_9475358<A> c_9475358, Function<C_8785082<?>, C_7644056<A, A>> function) {
        return this.m_4159597(string, c_9475358, c_9475358, function, new BitSet());
    }

    protected <A, B> C_6383824 m_6175591(String string, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return this.m_4159597(string, c_9475358, c_94753582, c_8785082 -> Optics.m_9536761((Function<A, B>)Function.identity()), new BitSet());
    }

    protected <A, B> C_6383824 m_8592687(String string, C_9475358<A> c_9475358, C_9475358<B> c_94753582, Function<C_8785082<?>, C_7644056<A, B>> function) {
        return this.m_4159597(string, c_9475358, c_94753582, function, new BitSet());
    }

    protected <A, B> C_6383824 m_4159597(
        String string, C_9475358<A> c_9475358, C_9475358<B> c_94753582, Function<C_8785082<?>, C_7644056<A, B>> function, BitSet bitSet
    ) {
        return this.m_7807769(
            c_9475358, C_6024409.m_3473324(C_2344460.m_3366523(string, c_9475358, c_94753582, new C_2182729.C_5174909<>(string, function)), bitSet)
        );
    }

    protected <A> C_6383824 m_2540837(String string, C_9475358<A> c_9475358, Function<C_2062529<?>, C_2062529<?>> function) {
        return this.m_3510969(string, c_9475358, function, new BitSet());
    }

    protected <A> C_6383824 m_3510969(String string, C_9475358<A> c_9475358, Function<C_2062529<?>, C_2062529<?>> function, BitSet bitSet) {
        return this.m_2692945(string, c_9475358, c_9475358, function, bitSet);
    }

    protected <A, B> C_6383824 m_0921830(String string, C_9475358<A> c_9475358, C_9475358<B> c_94753582, Function<C_2062529<?>, C_2062529<?>> function) {
        return this.m_2692945(string, c_9475358, c_94753582, function, new BitSet());
    }

    protected <A, B> C_6383824 m_2692945(
        String string, C_9475358<A> c_9475358, C_9475358<B> c_94753582, Function<C_2062529<?>, C_2062529<?>> function, BitSet bitSet
    ) {
        return this.m_7807769(c_9475358, m_0799798(string, c_9475358, c_94753582, function, bitSet));
    }

    public static <A, B> C_6024409<A, B> m_0799798(
        String string, C_9475358<A> c_9475358, C_9475358<B> c_94753582, Function<C_2062529<?>, C_2062529<?>> function, BitSet bitSet
    ) {
        return C_6024409.m_3473324(C_2344460.m_3366523(string, c_9475358, c_94753582, new C_2182729.C_5174909<>(string, c_8785082 -> object -> {
            C_2062529<?> c_2062529 = function.apply(new C_2062529<>(c_9475358, c_8785082, object));
            if (!c_94753582.m_4705506(c_2062529.f_8939958, true)) {
                throw new IllegalStateException(String.format("Dynamic type check failed: %s not equal to %s", c_94753582, c_2062529.f_8939958));
            } else {
                return (B)c_2062529.f_2584072;
            }
        })), bitSet);
    }

    protected <A, B> C_6383824 m_7807769(C_9475358<A> c_9475358, C_6024409<A, B> c_6024409) {
        return C_6383824.m_4353302(C_6383824.m_9922839(C_6383824.m_2608146(c_9475358, c_6024409), DataFixes.f_3940588, true), this::m_5825070);
    }

    protected void m_5825070(C_9475358<?> c_9475358) {
        f_3747226.info("Not matched: " + this + " " + c_9475358);
    }

    public final int m_1801684() {
        return this.m_5723448().m_5255378();
    }

    public C_6383824 m_8929370() {
        if (this.f_0275551 == null) {
            this.f_0275551 = this.m_2569017();
        }

        return this.f_0275551;
    }

    protected abstract C_6383824 m_2569017();

    protected C_2367458 m_6724949() {
        return this.f_5567193 ? DataFixes.m_8155768(this.m_1801684() - 1) : this.m_5723448();
    }

    protected C_2367458 m_5723448() {
        return this.f_1026263;
    }

    static final class C_5174909<A, B> implements Function<C_8785082<?>, C_7644056<A, B>> {
        private final String f_4414272;
        private final Function<C_8785082<?>, C_7644056<A, B>> f_4313517;

        public C_5174909(String string, Function<C_8785082<?>, C_7644056<A, B>> function) {
            this.f_4414272 = string;
            this.f_4313517 = function;
        }

        public C_7644056<A, B> apply(C_8785082<?> c_8785082) {
            return this.f_4313517.apply(c_8785082);
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_2182729.C_5174909<?, ?> c_5174909 = (C_2182729.C_5174909<?, ?>)object;
                return Objects.equals(this.f_4414272, c_5174909.f_4414272);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_4414272);
        }
    }
}

