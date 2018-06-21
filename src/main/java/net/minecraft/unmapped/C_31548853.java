package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;

public final class C_31548853 implements C_00455740 {
    private final String f_73751421;
    private final C_00455740 f_19361808;

    public C_31548853(String string, C_00455740 c_00455740) {
        this.f_73751421 = string;
        this.f_19361808 = c_00455740;
    }

    @Override
    public int m_85556432() {
        return this.f_19361808.m_85556432();
    }

    @Override
    public C_97844159 m_32019652(C_97844159 c_97844159) {
        return i -> C_17592268.m_65684056(this.f_73751421, this.f_19361808.m_32019652(c_97844159).m_44626138(i));
    }

    @Override
    public <A, B> C_73660072<A, B> m_03443722(C_73660072<A, B> c_73660072, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return C_97844159.m_46992819(i -> this.f_19361808.m_03443722(c_73660072, c_50967849, c_509678492).m_76483207(i));
    }

    @Override
    public IntFunction<C_14068168<?, ?>> m_75474130(C_97844159 c_97844159, IntFunction<C_14068168<?, ?>> intFunction) {
        return i -> {
            C_14068168<?, ?> c_14068168 = this.f_19361808.m_75474130(c_97844159, intFunction).apply(i);
            return this.m_06220981(c_97844159, i, c_14068168);
        };
    }

    private <A> C_14068168<C_16692459<String, A>, ?> m_06220981(C_97844159 c_97844159, int i, C_14068168<A, ?> c_14068168) {
        return C_31548853.C_44078385.m_43667551((C_31548853.C_44078385<A>)this.m_32019652(c_97844159).m_44626138(i), c_14068168);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_31548853)) {
            return false;
        }

        C_31548853 c_31548853 = (C_31548853)object;
        return Objects.equals(this.f_73751421, c_31548853.f_73751421) && Objects.equals(this.f_19361808, c_31548853.f_19361808);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_73751421, this.f_19361808);
    }

    @Override
    public String toString() {
        return "NamedTypeTag[" + this.f_73751421 + ": " + this.f_19361808 + "]";
    }

    public static final class C_44078385<A> extends C_50967849<C_16692459<String, A>> {
        protected final String f_28662835;
        protected final C_50967849<A> f_22643891;

        public C_44078385(String string, C_50967849<A> c_50967849) {
            this.f_28662835 = string;
            this.f_22643891 = c_50967849;
        }

        public static <A, B> C_14068168<C_16692459<String, A>, ?> m_43667551(C_31548853.C_44078385<A> c_44078385, C_14068168<A, B> c_14068168) {
            return Objects.equals(c_14068168.m_17381176().m_03897081(), C_14737447.m_39427980())
                ? C_14068168.m_19849292(c_44078385)
                : m_56118038(
                    c_44078385,
                    c_14068168,
                    m_73148380(c_44078385.f_28662835, C_77493202.m_18749896(c_14068168.m_17381176().m_18281443(), c_14068168.m_17381176().m_55360476()))
                );
        }

        @Override
        public C_14068168<C_16692459<String, A>, ?> m_12519100(C_43273078 c_43273078, boolean bl) {
            C_14068168<A, ?> c_14068168 = this.f_22643891.m_20121883(c_43273078);
            return m_43667551(this, c_14068168);
        }

        @Override
        public C_00455740 m_13396519() {
            return C_17592268.m_12792909(this.f_28662835, this.f_22643891.m_67221555());
        }

        @Override
        public Optional<C_57879492.C_86853855<?>> m_16225006(String string, int i) {
            return this.f_22643891.m_16225006(string, i);
        }

        @Override
        public Optional<C_50967849<?>> m_96797657(int i) {
            return this.f_22643891.m_96797657(i);
        }

        @Override
        public <T> C_16692459<T, Optional<C_16692459<String, A>>> m_84768565(C_30519644<T> c_30519644, T object) {
            return this.f_22643891
                .m_84768565(c_30519644, object)
                .m_12029887(optional -> optional.map(objectx -> C_16692459.m_80240729(this.f_28662835, (A)objectx)));
        }

        public <T> T m_34915299(C_30519644<T> c_30519644, T object, C_16692459<String, A> c_16692459) {
            if (!Objects.equals(c_16692459.m_91473050(), this.f_28662835)) {
                throw new IllegalStateException("Named type name doesn't match: expected: " + this.f_28662835 + ", got: " + c_16692459.m_91473050());
            } else {
                return this.f_22643891.m_45288681(c_30519644, object, c_16692459.m_43755248());
            }
        }

        @Override
        public String toString() {
            return "NamedType[\"" + this.f_28662835 + "\", " + this.f_22643891 + "]";
        }

        @Override
        public boolean m_26727293(Object object, boolean bl) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof C_31548853.C_44078385)) {
                return false;
            }

            C_31548853.C_44078385<?> c_44078385 = (C_31548853.C_44078385<?>)object;
            return Objects.equals(this.f_28662835, c_44078385.f_28662835) && this.f_22643891.m_26727293(c_44078385.f_22643891, bl);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_28662835, this.f_22643891);
        }

        @Override
        public Optional<C_50967849<?>> m_39393719(String string) {
            return this.f_22643891.m_39393719(string);
        }

        @Override
        public Optional<C_16692459<String, A>> m_96014641(C_30519644<?> c_30519644) {
            return this.f_22643891.m_96014641(c_30519644).map(object -> C_16692459.m_80240729(this.f_28662835, (A)object));
        }

        @Override
        public <FT, FR> C_24124181<C_77493202<C_16692459<String, A>, ?, FT, FR>, C_50967849.C_15783759> m_64813052(
            C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
        ) {
            return this.f_22643891
                .m_51044219(c_50967849, c_509678492, c_28423354, bl)
                .m_56666845(c_77493202 -> m_73148380(this.f_28662835, (C_77493202<A, ?, FT, FR>)c_77493202));
        }

        protected static <A, B, FT, FR> C_77493202<C_16692459<String, A>, C_16692459<String, B>, FT, FR> m_73148380(
            String string, C_77493202<A, B, FT, FR> c_77493202
        ) {
            Builder builder = ImmutableSet.builder();
            builder.addAll(c_77493202.m_68525226());
            builder.add(Cartesian.Mu.f_03517617);
            return new C_77493202<>(
                builder.build(),
                C_17592268.m_65684056(string, c_77493202.m_56697986()),
                C_17592268.m_65684056(string, c_77493202.m_21889140()),
                c_77493202.m_15019532(),
                c_77493202.m_51780637(),
                Optics.m_86062014().m_22645825(c_77493202.m_36577497())
            );
        }
    }
}

