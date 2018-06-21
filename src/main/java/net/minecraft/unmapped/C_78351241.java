package net.minecraft.unmapped;

import java.util.BitSet;
import java.util.Objects;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.util.datafix.optics.Optics;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class C_78351241 {
    private static final Logger f_36294939 = LogManager.getLogger();
    private final C_16776919 f_46732824;
    private final boolean f_76582128;
    @Nullable
    private C_43273078 f_04814021;

    public C_78351241(C_16776919 c_16776919, boolean bl) {
        this.f_46732824 = c_16776919;
        this.f_76582128 = bl;
    }

    protected <A> C_43273078 m_97858982(String string, C_50967849<A> c_50967849, Function<C_30519644<?>, C_84040674<A, A>> function) {
        return this.m_10652719(string, c_50967849, c_50967849, function, new BitSet());
    }

    protected <A, B> C_43273078 m_88144890(String string, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return this.m_10652719(string, c_50967849, c_509678492, c_30519644 -> Optics.m_57778263((Function<A, B>)Function.identity()), new BitSet());
    }

    protected <A, B> C_43273078 m_18511858(
        String string, C_50967849<A> c_50967849, C_50967849<B> c_509678492, Function<C_30519644<?>, C_84040674<A, B>> function
    ) {
        return this.m_10652719(string, c_50967849, c_509678492, function, new BitSet());
    }

    protected <A, B> C_43273078 m_10652719(
        String string, C_50967849<A> c_50967849, C_50967849<B> c_509678492, Function<C_30519644<?>, C_84040674<A, B>> function, BitSet bitSet
    ) {
        return this.m_33620887(
            c_50967849, C_14068168.m_93682829(C_78771397.m_43793311(string, c_50967849, c_509678492, new C_78351241.C_10036783<>(string, function)), bitSet)
        );
    }

    protected <A> C_43273078 m_72574737(String string, C_50967849<A> c_50967849, Function<C_32811432<?>, C_32811432<?>> function) {
        return this.m_66213239(string, c_50967849, function, new BitSet());
    }

    protected <A> C_43273078 m_66213239(String string, C_50967849<A> c_50967849, Function<C_32811432<?>, C_32811432<?>> function, BitSet bitSet) {
        return this.m_90463431(string, c_50967849, c_50967849, function, bitSet);
    }

    protected <A, B> C_43273078 m_17688254(String string, C_50967849<A> c_50967849, C_50967849<B> c_509678492, Function<C_32811432<?>, C_32811432<?>> function) {
        return this.m_90463431(string, c_50967849, c_509678492, function, new BitSet());
    }

    protected <A, B> C_43273078 m_90463431(
        String string, C_50967849<A> c_50967849, C_50967849<B> c_509678492, Function<C_32811432<?>, C_32811432<?>> function, BitSet bitSet
    ) {
        return this.m_33620887(c_50967849, m_57916956(string, c_50967849, c_509678492, function, bitSet));
    }

    public static <A, B> C_14068168<A, B> m_57916956(
        String string, C_50967849<A> c_50967849, C_50967849<B> c_509678492, Function<C_32811432<?>, C_32811432<?>> function, BitSet bitSet
    ) {
        return C_14068168.m_93682829(C_78771397.m_43793311(string, c_50967849, c_509678492, new C_78351241.C_10036783<>(string, c_30519644 -> object -> {
            C_32811432<?> c_32811432 = function.apply(new C_32811432<>(c_50967849, c_30519644, object));
            if (!c_509678492.m_26727293(c_32811432.f_57686392, true)) {
                throw new IllegalStateException(String.format("Dynamic type check failed: %s not equal to %s", c_509678492, c_32811432.f_57686392));
            } else {
                return (B)c_32811432.f_18342237;
            }
        })), bitSet);
    }

    protected <A, B> C_43273078 m_33620887(C_50967849<A> c_50967849, C_14068168<A, B> c_14068168) {
        return C_43273078.m_41491619(C_43273078.m_28657576(C_43273078.m_58743235(c_50967849, c_14068168), DataFixes.f_66045656, true), this::m_09754044);
    }

    protected void m_09754044(C_50967849<?> c_50967849) {
        f_36294939.info("Not matched: " + this + " " + c_50967849);
    }

    public final int m_37137692() {
        return this.m_25473915().m_89077914();
    }

    public C_43273078 m_41344698() {
        if (this.f_04814021 == null) {
            this.f_04814021 = this.m_01806794();
        }

        return this.f_04814021;
    }

    protected abstract C_43273078 m_01806794();

    protected C_16776919 m_72622138() {
        return this.f_76582128 ? DataFixes.m_90405696(this.m_37137692() - 1) : this.m_25473915();
    }

    protected C_16776919 m_25473915() {
        return this.f_46732824;
    }

    static final class C_10036783<A, B> implements Function<C_30519644<?>, C_84040674<A, B>> {
        private final String f_20370367;
        private final Function<C_30519644<?>, C_84040674<A, B>> f_50200296;

        public C_10036783(String string, Function<C_30519644<?>, C_84040674<A, B>> function) {
            this.f_20370367 = string;
            this.f_50200296 = function;
        }

        public C_84040674<A, B> apply(C_30519644<?> c_30519644) {
            return this.f_50200296.apply(c_30519644);
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_78351241.C_10036783<?, ?> c_10036783 = (C_78351241.C_10036783<?, ?>)object;
                return Objects.equals(this.f_20370367, c_10036783.f_20370367);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_20370367);
        }
    }
}

