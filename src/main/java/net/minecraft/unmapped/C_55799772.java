package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;

public final class C_55799772 implements C_00455740 {
    private final C_00455740 f_17603285;
    private final C_55799772.C_22111894 f_98070898;
    private final C_55799772.C_22111894 f_99445973;

    public C_55799772(C_00455740 c_00455740, C_55799772.C_22111894 c_22111894, C_55799772.C_22111894 c_221118942) {
        this.f_17603285 = c_00455740;
        this.f_98070898 = c_22111894;
        this.f_99445973 = c_221118942;
    }

    @Override
    public int m_85556432() {
        return this.f_17603285.m_85556432();
    }

    @Override
    public C_97844159 m_32019652(C_97844159 c_97844159) {
        return i -> C_17592268.m_43123515(this.f_17603285.m_32019652(c_97844159).m_44626138(i), this.f_98070898, this.f_99445973);
    }

    @Override
    public <A, B> C_73660072<A, B> m_03443722(C_73660072<A, B> c_73660072, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return C_97844159.m_46992819(i -> this.f_17603285.m_03443722(c_73660072, c_50967849, c_509678492).m_76483207(i));
    }

    @Override
    public IntFunction<C_14068168<?, ?>> m_75474130(C_97844159 c_97844159, IntFunction<C_14068168<?, ?>> intFunction) {
        return i -> {
            C_14068168<?, ?> c_14068168 = this.f_17603285.m_75474130(c_97844159, intFunction).apply(i);
            return this.m_97355514(c_97844159, i, c_14068168);
        };
    }

    private <A> C_14068168<A, ?> m_97355514(C_97844159 c_97844159, int i, C_14068168<A, ?> c_14068168) {
        return C_55799772.C_83849700.m_53943947((C_55799772.C_83849700<A>)this.m_32019652(c_97844159).m_44626138(i), c_14068168);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_55799772)) {
            return false;
        }

        C_55799772 c_55799772 = (C_55799772)object;
        return Objects.equals(this.f_17603285, c_55799772.f_17603285)
            && Objects.equals(this.f_98070898, c_55799772.f_98070898)
            && Objects.equals(this.f_99445973, c_55799772.f_99445973);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_17603285, this.f_98070898, this.f_99445973);
    }

    @Override
    public String toString() {
        return "Hook[" + this.f_17603285 + ", " + this.f_98070898 + ", " + this.f_99445973 + "]";
    }

    public interface C_22111894 {
        C_55799772.C_22111894 f_88010124 = new C_55799772.C_22111894() {
            @Override
            public <T> T m_38705633(C_30519644<T> c_30519644, T object) {
                return object;
            }
        };

        <T> T m_38705633(C_30519644<T> c_30519644, T object);
    }

    public static final class C_83849700<A> extends C_50967849<A> {
        private final C_50967849<A> f_36822823;
        private final C_55799772.C_22111894 f_16394030;
        private final C_55799772.C_22111894 f_59984231;

        public C_83849700(C_50967849<A> c_50967849, C_55799772.C_22111894 c_22111894, C_55799772.C_22111894 c_221118942) {
            this.f_36822823 = c_50967849;
            this.f_16394030 = c_22111894;
            this.f_59984231 = c_221118942;
        }

        @Override
        public <T> C_16692459<T, Optional<A>> m_84768565(C_30519644<T> c_30519644, T object) {
            return this.f_36822823.m_84768565(c_30519644, this.f_16394030.m_38705633(c_30519644, object));
        }

        @Override
        public <T> T m_45288681(C_30519644<T> c_30519644, T object, A object2) {
            return this.f_59984231.m_38705633(c_30519644, this.f_36822823.m_45288681(c_30519644, object, object2));
        }

        @Override
        public C_14068168<A, ?> m_12519100(C_43273078 c_43273078, boolean bl) {
            return m_53943947(this, this.f_36822823.m_20121883(c_43273078));
        }

        @Override
        public C_00455740 m_13396519() {
            return C_17592268.m_85802030(this.f_36822823.m_67221555(), this.f_16394030, this.f_59984231);
        }

        @Override
        public Optional<C_57879492.C_86853855<?>> m_16225006(String string, int i) {
            return this.f_36822823.m_16225006(string, i);
        }

        @Override
        public Optional<C_50967849<?>> m_96797657(int i) {
            return this.f_36822823.m_96797657(i);
        }

        @Override
        public Optional<C_50967849<?>> m_39393719(String string) {
            return this.f_36822823.m_39393719(string);
        }

        @Override
        public Optional<A> m_96014641(C_30519644<?> c_30519644) {
            return this.f_36822823.m_96014641(c_30519644);
        }

        @Override
        public <FT, FR> C_24124181<C_77493202<A, ?, FT, FR>, C_50967849.C_15783759> m_64813052(
            C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
        ) {
            return this.f_36822823
                .m_51044219(c_50967849, c_509678492, c_28423354, bl)
                .m_56666845(c_77493202 -> m_79459291((C_77493202<A, ?, FT, FR>)c_77493202, this.f_16394030, this.f_59984231));
        }

        public static <A, B> C_14068168<A, ?> m_53943947(C_55799772.C_83849700<A> c_83849700, C_14068168<A, B> c_14068168) {
            return Objects.equals(c_14068168.m_17381176().m_03897081(), C_14737447.m_39427980())
                ? C_14068168.m_19849292(c_83849700)
                : m_56118038(
                    c_83849700,
                    c_14068168,
                    m_79459291(
                        C_77493202.m_18749896(c_14068168.m_17381176().m_18281443(), c_14068168.m_17381176().m_55360476()),
                        c_83849700.f_16394030,
                        c_83849700.f_59984231
                    )
                );
        }

        protected static <A, B, FT, FR> C_77493202<A, B, FT, FR> m_79459291(
            C_77493202<A, B, FT, FR> c_77493202, C_55799772.C_22111894 c_22111894, C_55799772.C_22111894 c_221118942
        ) {
            return new C_77493202<>(
                c_77493202.m_68525226(),
                C_17592268.m_43123515(c_77493202.m_56697986(), c_22111894, c_221118942),
                C_17592268.m_43123515(c_77493202.m_21889140(), c_22111894, c_221118942),
                c_77493202.m_15019532(),
                c_77493202.m_51780637(),
                c_77493202.m_36577497()
            );
        }

        @Override
        public String toString() {
            return "HookType[" + this.f_36822823 + ", " + this.f_16394030 + ", " + this.f_59984231 + "]";
        }

        @Override
        public boolean m_26727293(Object object, boolean bl) {
            if (!(object instanceof C_55799772.C_83849700)) {
                return false;
            }

            C_55799772.C_83849700<?> c_83849700 = (C_55799772.C_83849700<?>)object;
            return this.f_36822823.m_26727293(c_83849700.f_36822823, bl)
                && Objects.equals(this.f_16394030, c_83849700.f_16394030)
                && Objects.equals(this.f_59984231, c_83849700.f_59984231);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_36822823, this.f_16394030, this.f_59984231);
        }
    }
}

