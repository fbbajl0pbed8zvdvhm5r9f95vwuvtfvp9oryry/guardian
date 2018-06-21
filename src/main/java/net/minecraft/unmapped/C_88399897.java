package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;

public final class C_88399897 implements C_00455740 {
    private final String f_27702830;
    private final int f_16280968;
    private final C_00455740 f_47316770;

    public C_88399897(String string, int i, C_00455740 c_00455740) {
        this.f_27702830 = string;
        this.f_16280968 = i;
        this.f_47316770 = c_00455740;
    }

    @Override
    public int m_85556432() {
        return Math.max(this.f_16280968 + 1, this.f_47316770.m_85556432());
    }

    @Override
    public C_97844159 m_32019652(final C_97844159 c_97844159) {
        return new C_97844159() {
            @Override
            public C_50967849<?> m_44626138(int i) {
                if (i < 0) {
                    throw new IndexOutOfBoundsException();
                } else {
                    return new C_88399897.C_49095071<>(
                        C_88399897.this.f_27702830, i, C_88399897.this.f_16280968, C_88399897.this.f_47316770.m_32019652(c_97844159).m_44626138(i)
                    );
                }
            }
        };
    }

    @Override
    public <A, B> C_73660072<A, B> m_03443722(C_73660072<A, B> c_73660072, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return C_97844159.m_46992819(i -> this.f_47316770.m_03443722(c_73660072, c_50967849, c_509678492).m_76483207(i));
    }

    @Override
    public IntFunction<C_14068168<?, ?>> m_75474130(C_97844159 c_97844159, IntFunction<C_14068168<?, ?>> intFunction) {
        return i -> {
            C_14068168<?, ?> c_14068168 = this.f_47316770.m_75474130(c_97844159, intFunction).apply(i);
            return this.m_44411078(c_97844159, i, c_14068168);
        };
    }

    private <A> C_14068168<?, ?> m_44411078(C_97844159 c_97844159, int i, C_14068168<A, ?> c_14068168) {
        return C_88399897.C_49095071.m_13934521((C_88399897.C_49095071<?>)this.m_32019652(c_97844159).m_44626138(i), c_14068168);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_88399897)) {
            return false;
        }

        C_88399897 c_88399897 = (C_88399897)object;
        return Objects.equals(this.f_27702830, c_88399897.f_27702830)
            && this.f_16280968 == c_88399897.f_16280968
            && Objects.equals(this.f_47316770, c_88399897.f_47316770);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_27702830, this.f_16280968, this.f_47316770);
    }

    @Override
    public String toString() {
        return "Tag[" + this.f_27702830 + ", " + this.f_16280968 + ": " + this.f_47316770 + "]";
    }

    public static final class C_49095071<A> extends C_50967849<A> {
        private final String f_11956980;
        private final int f_85431063;
        private final int f_68225814;
        private final C_50967849<A> f_55316761;

        public C_49095071(String string, int i, int j, C_50967849<A> c_50967849) {
            this.f_11956980 = string;
            this.f_85431063 = i;
            this.f_68225814 = j;
            this.f_55316761 = c_50967849;
        }

        @Override
        public <T> C_16692459<T, Optional<A>> m_84768565(C_30519644<T> c_30519644, T object) {
            return this.f_85431063 != this.f_68225814 ? C_16692459.m_80240729(object, Optional.empty()) : this.f_55316761.m_84768565(c_30519644, object);
        }

        @Override
        public <T> T m_45288681(C_30519644<T> c_30519644, T object, A object2) {
            return this.f_55316761.m_45288681(c_30519644, object, object2);
        }

        public static <A, B> C_14068168<A, ?> m_13934521(C_88399897.C_49095071<A> c_49095071, C_14068168<A, B> c_14068168) {
            return Objects.equals(c_14068168.m_17381176().m_03897081(), C_14737447.m_39427980())
                ? C_14068168.m_19849292(c_49095071)
                : C_50967849.m_56118038(
                    c_49095071,
                    c_14068168,
                    m_28722851(c_49095071, C_77493202.m_18749896(c_14068168.m_17381176().m_18281443(), c_14068168.m_17381176().m_55360476()))
                );
        }

        @Override
        public C_14068168<A, ?> m_12519100(C_43273078 c_43273078, boolean bl) {
            return m_13934521(this, this.f_55316761.m_20121883(c_43273078));
        }

        @Override
        public C_00455740 m_13396519() {
            return C_17592268.m_52813612(this.f_11956980, this.f_68225814, this.f_55316761.m_67221555());
        }

        @Override
        public Optional<C_57879492.C_86853855<?>> m_16225006(String string, int i) {
            return i == this.f_68225814 ? this.f_55316761.m_16225006(string, i) : Optional.empty();
        }

        @Override
        public Optional<C_50967849<?>> m_96797657(int i) {
            return i == this.f_68225814 ? Optional.of(this.f_55316761) : Optional.empty();
        }

        @Override
        public Optional<C_50967849<?>> m_39393719(String string) {
            return this.f_85431063 == this.f_68225814 ? this.f_55316761.m_39393719(string) : Optional.empty();
        }

        @Override
        public Optional<A> m_96014641(C_30519644<?> c_30519644) {
            return this.f_85431063 == this.f_68225814 ? this.f_55316761.m_96014641(c_30519644) : Optional.empty();
        }

        @Override
        public <FT, FR> C_24124181<C_77493202<A, ?, FT, FR>, C_50967849.C_15783759> m_64813052(
            C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
        ) {
            return this.f_85431063 != this.f_68225814
                ? C_24124181.m_35805582(new C_50967849.C_15783759("Incorrect index in CheckType"))
                : this.f_55316761
                    .m_51044219(c_50967849, c_509678492, c_28423354, bl)
                    .m_56666845(c_77493202 -> m_28722851(this, (C_77493202<A, ?, FT, FR>)c_77493202));
        }

        protected static <A, B, FT, FR> C_77493202<A, B, FT, FR> m_28722851(C_88399897.C_49095071<A> c_49095071, C_77493202<A, B, FT, FR> c_77493202) {
            return new C_77493202<>(
                c_77493202.m_68525226(),
                c_49095071,
                new C_88399897.C_49095071<>(c_49095071.f_11956980, c_49095071.f_85431063, c_49095071.f_68225814, c_77493202.m_21889140()),
                c_77493202.m_15019532(),
                c_77493202.m_51780637(),
                c_77493202.m_36577497()
            );
        }

        @Override
        public String toString() {
            return "TypeTag[" + this.f_85431063 + "~" + this.f_68225814 + "][" + this.f_11956980 + ": " + this.f_55316761 + "]";
        }

        @Override
        public boolean m_26727293(Object object, boolean bl) {
            if (!(object instanceof C_88399897.C_49095071)) {
                return false;
            }

            C_88399897.C_49095071<?> c_49095071 = (C_88399897.C_49095071<?>)object;
            return this.f_85431063 == c_49095071.f_85431063
                && this.f_68225814 == c_49095071.f_68225814
                && this.f_55316761.m_26727293(c_49095071.f_55316761, bl);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_85431063, this.f_68225814, this.f_55316761);
        }
    }
}

