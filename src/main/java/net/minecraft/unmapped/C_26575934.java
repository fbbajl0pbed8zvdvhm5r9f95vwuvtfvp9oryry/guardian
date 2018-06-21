package net.minecraft.unmapped;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.IntFunction;
import java.util.stream.Collectors;

public final class C_26575934 implements C_00455740 {
    private final String f_71226047;
    private final C_00455740 f_09024358;

    public C_26575934(String string, C_00455740 c_00455740) {
        this.f_71226047 = string;
        this.f_09024358 = c_00455740;
    }

    @Override
    public int m_85556432() {
        return this.f_09024358.m_85556432();
    }

    @Override
    public C_97844159 m_32019652(final C_97844159 c_97844159) {
        return new C_97844159() {
            @Override
            public C_50967849<?> m_44626138(int i) {
                return C_17592268.m_09416411(C_26575934.this.f_71226047, C_26575934.this.f_09024358.m_32019652(c_97844159).m_44626138(i));
            }
        };
    }

    @Override
    public <A, B> C_73660072<A, B> m_03443722(C_73660072<A, B> c_73660072, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return C_97844159.m_46992819(i -> this.f_09024358.m_03443722(c_73660072, c_50967849, c_509678492).m_76483207(i));
    }

    @Override
    public IntFunction<C_14068168<?, ?>> m_75474130(C_97844159 c_97844159, IntFunction<C_14068168<?, ?>> intFunction) {
        return this.f_09024358.m_75474130(c_97844159, intFunction);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_26575934)) {
            return false;
        }

        C_26575934 c_26575934 = (C_26575934)object;
        return Objects.equals(this.f_71226047, c_26575934.f_71226047) && Objects.equals(this.f_09024358, c_26575934.f_09024358);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_71226047, this.f_09024358);
    }

    @Override
    public String toString() {
        return "NameTag[" + this.f_71226047 + ": " + this.f_09024358 + "]";
    }

    public static final class C_42523119<A> extends C_50967849<A> {
        protected final String f_14808157;
        protected final C_50967849<A> f_77584652;

        public C_42523119(String string, C_50967849<A> c_50967849) {
            this.f_14808157 = string;
            this.f_77584652 = c_50967849;
        }

        @Override
        public C_14068168<A, ?> m_12519100(C_43273078 c_43273078, boolean bl) {
            C_14068168<A, ?> c_14068168 = this.f_77584652.m_20121883(c_43273078);
            return C_14068168.m_93682829(this.m_12975138(c_14068168.m_17381176()), c_14068168.m_24310443());
        }

        private <B> C_78771397<A, ?> m_12975138(C_78771397<A, B> c_78771397) {
            return Objects.equals(c_78771397.m_03897081(), C_14737447.m_39427980())
                ? C_78771397.m_39388608(this)
                : C_78771397.m_46506640(this, C_17592268.m_09416411(this.f_14808157, c_78771397.m_55360476()), c_78771397.m_03897081());
        }

        @Override
        public C_00455740 m_13396519() {
            return C_17592268.m_75956667(this.f_14808157, this.f_77584652.m_67221555());
        }

        @Override
        public <T> C_16692459<T, Optional<A>> m_84768565(C_30519644<T> c_30519644, T object) {
            Optional<Map<T, T>> optional = c_30519644.m_39398547(object);
            T object2 = c_30519644.m_67888972(this.f_14808157);
            if (optional.isPresent() && optional.get().containsKey(object2)) {
                T object3 = optional.get().get(object2);
                Optional<A> optional2 = this.f_77584652.m_84768565(c_30519644, object3).m_43755248();
                if (optional2.isPresent()) {
                    return C_16692459.m_80240729(
                        c_30519644.m_82865882(
                            optional.get()
                                .entrySet()
                                .stream()
                                .filter(entry -> !Objects.equals(entry.getKey(), object2))
                                .collect(Collectors.toMap(Entry::getKey, Entry::getValue))
                        ),
                        optional2
                    );
                }
            }

            return C_16692459.m_80240729(object, Optional.empty());
        }

        @Override
        public <T> T m_45288681(C_30519644<T> c_30519644, T object, A object2) {
            return c_30519644.m_17616074(
                object, c_30519644.m_67888972(this.f_14808157), this.f_77584652.m_45288681(c_30519644, c_30519644.m_91957396(), object2)
            );
        }

        @Override
        public String toString() {
            return "Tag[\"" + this.f_14808157 + "\", " + this.f_77584652 + "]";
        }

        @Override
        public boolean m_26727293(Object object, boolean bl) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_26575934.C_42523119<?> c_42523119 = (C_26575934.C_42523119<?>)object;
                return Objects.equals(this.f_14808157, c_42523119.f_14808157) && this.f_77584652.m_26727293(c_42523119.f_77584652, bl);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_14808157, this.f_77584652);
        }

        @Override
        public Optional<C_50967849<?>> m_39393719(String string) {
            return Objects.equals(string, this.f_14808157) ? Optional.of(this.f_77584652) : Optional.empty();
        }

        @Override
        public Optional<A> m_96014641(C_30519644<?> c_30519644) {
            return this.f_77584652.m_96014641(c_30519644);
        }

        @Override
        public <FT, FR> C_24124181<C_77493202<A, ?, FT, FR>, C_50967849.C_15783759> m_64813052(
            C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
        ) {
            return this.f_77584652.m_51044219(c_50967849, c_509678492, c_28423354, bl).m_56666845(this::m_89420533);
        }

        private <B, FT, FR> C_77493202<A, B, FT, FR> m_89420533(C_77493202<A, B, FT, FR> c_77493202) {
            return new C_77493202<>(
                c_77493202.m_68525226(),
                C_17592268.m_09416411(this.f_14808157, c_77493202.m_56697986()),
                C_17592268.m_09416411(this.f_14808157, c_77493202.m_21889140()),
                c_77493202.m_15019532(),
                c_77493202.m_51780637(),
                c_77493202.m_36577497()
            );
        }

        public String m_33367392() {
            return this.f_14808157;
        }

        public C_50967849<A> m_73283026() {
            return this.f_77584652;
        }
    }
}

