package net.minecraft.unmapped;

import java.util.BitSet;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import org.apache.commons.lang3.ObjectUtils;

public final class C_38778525 implements C_00455740 {
    private final int f_76526937;

    public C_38778525(int i) {
        this.f_76526937 = i;
    }

    @Override
    public int m_85556432() {
        return this.f_76526937 + 1;
    }

    @Override
    public C_97844159 m_32019652(C_97844159 c_97844159) {
        final C_50967849<?> c_50967849 = c_97844159.m_44626138(this.f_76526937);
        return new C_97844159() {
            @Override
            public C_50967849<?> m_44626138(int i) {
                return c_50967849;
            }
        };
    }

    @Override
    public <A, B> C_73660072<A, B> m_03443722(C_73660072<A, B> c_73660072, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return C_97844159.m_46992819(i -> c_73660072.m_76483207(this.f_76526937));
    }

    @Override
    public IntFunction<C_14068168<?, ?>> m_75474130(C_97844159 c_97844159, IntFunction<C_14068168<?, ?>> intFunction) {
        return i -> {
            C_14068168<?, ?> c_14068168 = intFunction.apply(this.f_76526937);
            return this.m_59483382(c_97844159, c_14068168);
        };
    }

    public <S, T> C_14068168<S, T> m_59483382(C_97844159 c_97844159, C_14068168<S, T> c_14068168) {
        C_50967849<?> c_50967849 = c_97844159.m_44626138(this.f_76526937);
        if (!(c_50967849 instanceof C_38778525.C_10384424)) {
            throw new IllegalArgumentException("Type error: Recursive point template template got a non-recursice type as an input.");
        }

        if (!Objects.equals(c_14068168.m_17381176().m_18281443(), ((C_38778525.C_10384424)c_50967849).m_26114401())) {
            throw new IllegalArgumentException("Type error: hmap function input type");
        }

        C_38778525.C_10384424<S> c_10384424 = (C_38778525.C_10384424<S>)c_50967849;
        C_38778525.C_10384424<T> c_103844242 = c_10384424.m_29931214().m_36278400(c_14068168.m_17381176().m_55360476(), null);
        BitSet bitSet = ObjectUtils.clone(c_14068168.m_24310443());
        bitSet.set(this.f_76526937);
        return C_14068168.m_93682829(C_78771397.m_46506640(c_10384424, c_103844242, c_14068168.m_17381176().m_03897081()), bitSet);
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof C_38778525 && this.f_76526937 == ((C_38778525)object).f_76526937;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_76526937);
    }

    @Override
    public String toString() {
        return "Id[" + this.f_76526937 + "]";
    }

    public static final class C_10384424<A> extends C_50967849<A> {
        private final C_07618270 f_28371884;
        private final int f_48395363;
        private final Supplier<C_50967849<A>> f_28225250;
        @Nullable
        private volatile C_50967849<A> f_75295993;

        public C_10384424(C_07618270 c_07618270, int i, Supplier<C_50967849<A>> supplier) {
            this.f_28371884 = c_07618270;
            this.f_48395363 = i;
            this.f_28225250 = supplier;
        }

        public C_07618270 m_29931214() {
            return this.f_28371884;
        }

        public C_50967849<A> m_26114401() {
            if (this.f_75295993 == null) {
                this.f_75295993 = this.f_28225250.get();
            }

            return this.f_75295993;
        }

        @Override
        public <T> C_16692459<T, Optional<A>> m_84768565(C_30519644<T> c_30519644, T object) {
            return this.m_26114401().m_84768565(c_30519644, object);
        }

        @Override
        public <T> T m_45288681(C_30519644<T> c_30519644, T object, A object2) {
            return this.m_26114401().m_45288681(c_30519644, object, object2);
        }

        @Override
        public C_14068168<A, ?> m_12519100(C_43273078 c_43273078, boolean bl) {
            return this.m_26114401().m_12519100(c_43273078, bl);
        }

        @Override
        public Optional<C_14068168<A, ?>> m_05985055(C_43273078 c_43273078, C_09727929 c_09727929, boolean bl) {
            return bl
                ? this.f_28371884.m_57585569(this.f_48395363, c_43273078, c_09727929).map(c_14068168 -> (C_14068168<A, ?>)c_14068168)
                : Optional.of(C_14068168.m_19849292(this));
        }

        @Override
        public C_00455740 m_13396519() {
            return C_17592268.m_87122380(this.f_48395363);
        }

        @Override
        public Optional<C_57879492.C_86853855<?>> m_16225006(String string, int i) {
            return this.m_26114401().m_16225006(string, this.f_48395363);
        }

        @Override
        public Optional<C_50967849<?>> m_96797657(int i) {
            return this.m_26114401().m_96797657(this.f_48395363);
        }

        @Override
        public Optional<C_50967849<?>> m_39393719(String string) {
            return this.m_26114401().m_39393719(string);
        }

        @Override
        public Optional<A> m_96014641(C_30519644<?> c_30519644) {
            return this.m_26114401().m_96014641(c_30519644);
        }

        @Override
        public <FT, FR> C_24124181<C_77493202<A, ?, FT, FR>, C_50967849.C_15783759> m_64813052(
            C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
        ) {
            return this.f_28371884.m_10200358(this.f_48395363, c_50967849, c_509678492, c_28423354, bl).m_56666845(c_77493202 -> {
                if (!Objects.equals(this, c_77493202.m_56697986())) {
                    throw new IllegalStateException(":/");
                } else {
                    return (C_77493202<A, ?, FT, FR>)c_77493202;
                }
            });
        }

        @Override
        public String toString() {
            return "MuType[" + this.f_28371884.m_75829575() + "_" + this.f_48395363 + "]";
        }

        @Override
        public boolean m_26727293(Object object, boolean bl) {
            if (!(object instanceof C_38778525.C_10384424)) {
                return false;
            }

            C_38778525.C_10384424<?> c_10384424 = (C_38778525.C_10384424<?>)object;
            return (bl || Objects.equals(this.f_28371884, c_10384424.f_28371884)) && this.f_48395363 == c_10384424.f_48395363;
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_28371884, this.f_48395363);
        }

        public C_78771397<A, A> m_77659917() {
            return C_78771397.m_46506640(this.m_26114401(), this, C_14737447.m_70395040(this));
        }
    }
}

