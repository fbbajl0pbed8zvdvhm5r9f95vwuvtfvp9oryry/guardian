package net.minecraft.unmapped;

import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.reflect.TypeToken;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.util.datafix.optics.Affine;
import net.minecraft.util.datafix.optics.Lens;
import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.Traversal;
import net.minecraft.util.datafix.optics.profunctors.AffineP;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class C_57879492<K> implements C_00455740 {
    private static final Logger f_71906421 = LogManager.getLogger();
    private final String f_29759384;
    private final C_50967849<K> f_47275533;
    private final Map<K, C_00455740> f_41176828;
    private final Map<C_16692459<C_97844159, Integer>, C_50967849<?>> f_13167582 = Maps.newHashMap();
    private final int f_19154806;

    public C_57879492(String string, C_50967849<K> c_50967849, Map<K, C_00455740> map) {
        this.f_29759384 = string;
        this.f_47275533 = c_50967849;
        this.f_41176828 = map;
        this.f_19154806 = map.values().stream().mapToInt(C_00455740::m_85556432).max().orElse(0);
    }

    @Override
    public int m_85556432() {
        return this.f_19154806;
    }

    @Override
    public C_97844159 m_32019652(C_97844159 c_97844159) {
        return i -> this.f_13167582
            .computeIfAbsent(
                C_16692459.m_80240729(c_97844159, i),
                c_16692459 -> C_17592268.m_74053374(
                    this.f_29759384,
                    this.f_47275533,
                    this.f_41176828
                        .entrySet()
                        .stream()
                        .map(
                            entry -> C_16692459.m_80240729(
                                entry.getKey(), entry.getValue().m_32019652((C_97844159)c_16692459.m_91473050()).m_44626138((Integer)c_16692459.m_43755248())
                            )
                        )
                        .collect(Collectors.toMap(C_16692459::m_91473050, C_16692459::m_43755248))
                )
            );
    }

    @Override
    public <A, B> C_73660072<A, B> m_03443722(C_73660072<A, B> c_73660072, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntFunction<C_14068168<?, ?>> m_75474130(C_97844159 c_97844159, IntFunction<C_14068168<?, ?>> intFunction) {
        return i -> {
            C_14068168<C_16692459<K, ?>, C_16692459<K, ?>> c_14068168 = C_14068168.m_19849292((C_57879492.C_86853855)this.m_32019652(c_97844159).m_44626138(i));

            for (Entry<K, C_00455740> entry : this.f_41176828.entrySet()) {
                C_14068168<?, ?> c_140681682 = entry.getValue().m_75474130(c_97844159, intFunction).apply(i);
                c_14068168 = C_57879492.C_86853855.m_06815698(entry.getKey(), (C_57879492.C_86853855<K>)c_14068168.m_17381176().m_55360476(), c_140681682)
                    .m_99819015(c_14068168);
            }

            return c_14068168;
        };
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_57879492)) {
            return false;
        }

        C_57879492<?> c_57879492 = (C_57879492<?>)object;
        return Objects.equals(this.f_29759384, c_57879492.f_29759384)
            && Objects.equals(this.f_47275533, c_57879492.f_47275533)
            && Objects.equals(this.f_41176828, c_57879492.f_41176828);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_29759384, this.f_47275533, this.f_41176828);
    }

    @Override
    public String toString() {
        return "TaggedChoice[" + this.f_29759384 + ", " + Joiner.on(", ").withKeyValueSeparator(" -> ").join(this.f_41176828) + "]";
    }

    public static final class C_86853855<K> extends C_50967849<C_16692459<K, ?>> {
        private final String f_82886366;
        private final C_50967849<K> f_97282063;
        protected final Map<K, C_50967849<?>> f_29279558;
        private final int f_87008388;

        public C_86853855(String string, C_50967849<K> c_50967849, Map<K, C_50967849<?>> map) {
            this.f_82886366 = string;
            this.f_97282063 = c_50967849;
            this.f_29279558 = map;
            this.f_87008388 = Objects.hash(string, c_50967849, map);
        }

        @Override
        public C_14068168<C_16692459<K, ?>, ?> m_12519100(C_43273078 c_43273078, boolean bl) {
            Map<K, ? extends C_14068168<?, ?>> map = this.f_29279558
                .entrySet()
                .stream()
                .map(entry -> c_43273078.m_34392379(entry.getValue()).map(c_14068168 -> C_16692459.m_80240729((K)entry.getKey(), c_14068168)))
                .filter(optional -> optional.isPresent() && !Objects.equals(optional.get().m_43755248().m_17381176().m_03897081(), C_14737447.m_39427980()))
                .map(Optional::get)
                .collect(Collectors.toMap(C_16692459::m_91473050, C_16692459::m_43755248));
            if (map.isEmpty()) {
                return C_14068168.m_19849292(this);
            }

            if (map.size() == 1) {
                Entry<K, ? extends C_14068168<?, ?>> entry = map.entrySet().iterator().next();
                return m_06815698(entry.getKey(), this, (C_14068168<?, ?>)entry.getValue());
            }

            Map<K, C_50967849<?>> map2 = Maps.newHashMap(this.f_29279558);
            BitSet bitSet = new BitSet();

            for (Entry<K, ? extends C_14068168<?, ?>> entry2 : map.entrySet()) {
                map2.put(entry2.getKey(), entry2.getValue().m_17381176().m_55360476());
                bitSet.or(entry2.getValue().m_24310443());
            }

            return C_14068168.m_93682829(
                C_78771397.m_46506640(
                    this,
                    C_17592268.m_74053374(this.f_82886366, this.f_97282063, map2),
                    C_14737447.m_17945705("TaggedChoiceTypeRewriteResult " + map.size(), new C_57879492.C_86853855.C_04297015<>(map))
                ),
                bitSet
            );
        }

        public static <K, FT, FR> C_14068168<C_16692459<K, ?>, C_16692459<K, ?>> m_06815698(
            K object, C_57879492.C_86853855<K> c_86853855, C_14068168<FT, FR> c_14068168
        ) {
            return C_50967849.m_56118038(
                c_86853855, c_14068168, C_77493202.m_01444903(c_86853855, object, c_14068168.m_17381176().m_18281443(), c_14068168.m_17381176().m_55360476())
            );
        }

        @Override
        public C_00455740 m_13396519() {
            return C_17592268.m_81513368(
                this.f_82886366,
                this.f_97282063,
                this.f_29279558
                    .entrySet()
                    .stream()
                    .map(entry -> C_16692459.m_80240729(entry.getKey(), entry.getValue().m_67221555()))
                    .collect(Collectors.toMap(C_16692459::m_91473050, C_16692459::m_43755248))
            );
        }

        @Override
        public <T> C_16692459<T, Optional<C_16692459<K, ?>>> m_84768565(C_30519644<T> c_30519644, T object) {
            Optional<Map<T, T>> optional = c_30519644.m_39398547(object);
            if (optional.isPresent()) {
                Map<T, T> map = optional.get();
                T object2 = c_30519644.m_67888972(this.f_82886366);
                if (map.containsKey(object2)) {
                    Optional<K> optional2 = this.f_97282063.m_84768565(c_30519644, map.get(object2)).m_43755248();
                    if (optional2.isPresent() && this.f_29279558.containsKey(optional2.get())) {
                        return this.f_29279558
                            .get(optional2.get())
                            .m_84768565(c_30519644, object)
                            .m_12029887(optional2x -> optional2x.map(objectx -> C_16692459.m_80240729(optional2.get(), objectx)));
                    }

                    if (SharedConstants.isDevelopment) {
                        throw new IllegalArgumentException("Unsupported key: " + optional2.get() + " in " + this);
                    }

                    C_57879492.f_71906421.warn("Unsupported key: {} in {}", optional2.get(), this);
                    return C_16692459.m_80240729(object, Optional.empty());
                }
            }

            return C_16692459.m_80240729(object, Optional.empty());
        }

        public <T> T m_65022081(C_30519644<T> c_30519644, T object, C_16692459<K, ?> c_16692459) {
            if (!this.f_29279558.containsKey(c_16692459.m_91473050())) {
                throw new IllegalArgumentException("Unsupported key: " + c_16692459.m_91473050() + " in " + this);
            }

            C_50967849<?> c_50967849 = this.f_29279558.get(c_16692459.m_91473050());
            return this.m_20045013(c_30519644, c_50967849, c_16692459.m_91473050(), c_16692459.m_43755248(), object);
        }

        private <T, A> T m_20045013(C_30519644<T> c_30519644, C_50967849<A> c_50967849, K object, Object object2, T object3) {
            return c_30519644.m_17616074(
                c_50967849.m_45288681(c_30519644, object3, (A)object2),
                c_30519644.m_67888972(this.f_82886366),
                this.f_97282063.m_45288681(c_30519644, c_30519644.m_91957396(), object)
            );
        }

        @Override
        public Optional<C_50967849<?>> m_39393719(String string) {
            return this.f_29279558
                .values()
                .stream()
                .map(c_50967849 -> c_50967849.m_39393719(string))
                .filter(Optional::isPresent)
                .findFirst()
                .flatMap(Function.identity());
        }

        @Override
        public Optional<C_16692459<K, ?>> m_96014641(C_30519644<?> c_30519644) {
            return this.f_29279558
                .entrySet()
                .stream()
                .map(entry -> entry.getValue().m_96014641(c_30519644).map(object -> C_16692459.m_80240729(entry.getKey(), object)))
                .filter(Optional::isPresent)
                .findFirst()
                .flatMap(Function.identity())
                .map(c_16692459 -> (C_16692459<K, ?>)c_16692459);
        }

        public Optional<C_32811432<C_16692459<K, ?>>> m_02252145(C_30519644<?> c_30519644, K object, Object object2) {
            return !this.f_29279558.containsKey(object)
                ? Optional.empty()
                : Optional.of(new C_32811432<>(this, c_30519644, C_16692459.m_80240729(object, object2)));
        }

        @Override
        public <FT, FR> C_24124181<C_77493202<C_16692459<K, ?>, ?, FT, FR>, C_50967849.C_15783759> m_64813052(
            C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
        ) {
            final Map<K, ? extends C_77493202<?, ?, FT, FR>> map = this.f_29279558
                .entrySet()
                .stream()
                .map(entry -> C_16692459.m_80240729(entry.getKey(), entry.getValue().m_51044219(c_50967849, c_509678492, c_28423354, bl)))
                .filter(c_16692459 -> c_16692459.m_43755248().m_41650156().isPresent())
                .map(c_16692459 -> c_16692459.m_12029887(c_24124181 -> c_24124181.m_41650156().get()))
                .collect(Collectors.toMap(C_16692459::m_91473050, C_16692459::m_43755248));
            if (map.isEmpty()) {
                return C_24124181.m_35805582(new C_50967849.C_15783759("Not found in any choices"));
            }

            if (map.size() == 1) {
                Entry<K, ? extends C_77493202<?, ?, FT, FR>> entry = map.entrySet().iterator().next();
                return C_24124181.m_30981803(this.m_70661949(this, entry.getKey(), (C_77493202<?, ?, FT, FR>)entry.getValue()));
            }

            Set set = Sets.newHashSet();
            map.values().forEach(c_77493202 -> set.addAll(c_77493202.m_68525226()));
            Optic<?, C_16692459<K, ?>, C_16692459<K, ?>, FT, FR> optic;
            TypeToken typeToken;
            if (C_77493202.m_64798016(set, Cartesian.Mu.f_03517617) && map.size() == this.f_29279558.size()) {
                typeToken = Cartesian.Mu.f_03517617;
                optic = new Lens<C_16692459<K, ?>, C_16692459<K, ?>, FT, FR>() {
                    public FT m_96347028(C_16692459<K, ?> c_16692459) {
                        C_77493202<?, ?, FT, FR> c_77493202 = (C_77493202<?, ?, FT, FR>)map.get(c_16692459.m_91473050());
                        return (FT)this.m_71898872(c_16692459, c_77493202);
                    }

                    private <S, T> FT m_71898872(C_16692459<K, ?> c_16692459, C_77493202<S, T, FT, FR> c_77493202) {
                        return Optics.m_07308856(c_77493202.m_16874573(Cartesian.Mu.f_03517617).orElseThrow(IllegalArgumentException::new))
                            .m_82123335((S)c_16692459.m_43755248());
                    }

                    public C_16692459<K, ?> m_66362062(FR object, C_16692459<K, ?> c_16692459) {
                        C_77493202<?, ?, FT, FR> c_77493202 = (C_77493202<?, ?, FT, FR>)map.get(c_16692459.m_91473050());
                        return this.m_49731585(object, c_16692459, c_77493202);
                    }

                    private <S, T> C_16692459<K, ?> m_49731585(FR object, C_16692459<K, ?> c_16692459, C_77493202<S, T, FT, FR> c_77493202) {
                        return C_16692459.m_80240729(
                            c_16692459.m_91473050(),
                            Optics.m_07308856(c_77493202.m_16874573(Cartesian.Mu.f_03517617).orElseThrow(IllegalArgumentException::new))
                                .m_94391484(object, (S)c_16692459.m_43755248())
                        );
                    }
                };
            } else if (C_77493202.m_64798016(set, AffineP.Mu.f_94789734)) {
                typeToken = AffineP.Mu.f_94789734;
                optic = new Affine<C_16692459<K, ?>, C_16692459<K, ?>, FT, FR>() {
                    public C_24124181<C_16692459<K, ?>, FT> m_09770715(C_16692459<K, ?> c_16692459) {
                        if (!map.containsKey(c_16692459.m_91473050())) {
                            return C_24124181.m_30981803(c_16692459);
                        }

                        C_77493202<?, ?, FT, FR> c_77493202 = (C_77493202<?, ?, FT, FR>)map.get(c_16692459.m_91473050());
                        return this.m_54423161(c_16692459, c_77493202);
                    }

                    private <S, T> C_24124181<C_16692459<K, ?>, FT> m_54423161(C_16692459<K, ?> c_16692459, C_77493202<S, T, FT, FR> c_77493202) {
                        return Optics.m_51001989(c_77493202.m_16874573(AffineP.Mu.f_94789734).orElseThrow(IllegalArgumentException::new))
                            .m_95169670((S)c_16692459.m_43755248())
                            .m_56666845(object -> C_16692459.m_80240729(c_16692459.m_91473050(), object));
                    }

                    public C_16692459<K, ?> m_78419415(FR object, C_16692459<K, ?> c_16692459) {
                        if (!map.containsKey(c_16692459.m_91473050())) {
                            return c_16692459;
                        }

                        C_77493202<?, ?, FT, FR> c_77493202 = (C_77493202<?, ?, FT, FR>)map.get(c_16692459.m_91473050());
                        return this.m_60958992(object, c_16692459, c_77493202);
                    }

                    private <S, T> C_16692459<K, ?> m_60958992(FR object, C_16692459<K, ?> c_16692459, C_77493202<S, T, FT, FR> c_77493202) {
                        return C_16692459.m_80240729(
                            c_16692459.m_91473050(),
                            Optics.m_51001989(c_77493202.m_16874573(AffineP.Mu.f_94789734).orElseThrow(IllegalArgumentException::new))
                                .m_14711103(object, (S)c_16692459.m_43755248())
                        );
                    }
                };
            } else {
                if (!C_77493202.m_64798016(set, TraversalP.Mu.f_62211163)) {
                    throw new IllegalStateException("Could not merge TaggedChoiceType optics, unknown bound: " + Arrays.toString(set.toArray()));
                }

                typeToken = TraversalP.Mu.f_62211163;
                optic = new Traversal<C_16692459<K, ?>, C_16692459<K, ?>, FT, FR>() {
                    @Override
                    public <F> C_84040674<C_16692459<K, ?>, C_79245188<F, C_16692459<K, ?>>> m_23089869(
                        C_43185448<F, ?> c_43185448, C_84040674<FT, C_79245188<F, FR>> c_84040674
                    ) {
                        return c_16692459 -> {
                            if (!map.containsKey(c_16692459.m_91473050())) {
                                return c_43185448.m_51558230(c_16692459);
                            }

                            C_77493202<?, ?, FT, FR> c_77493202 = (C_77493202<?, ?, FT, FR>)map.get(c_16692459.m_91473050());
                            return this.m_17629883(c_43185448, c_84040674, c_16692459, c_77493202);
                        };
                    }

                    private <S, T, F> C_79245188<F, C_16692459<K, ?>> m_17629883(
                        C_43185448<F, ?> c_43185448,
                        C_84040674<FT, C_79245188<F, FR>> c_84040674,
                        C_16692459<K, ?> c_16692459,
                        C_77493202<S, T, FT, FR> c_77493202
                    ) {
                        Traversal<S, T, FT, FR> traversal = Optics.m_50759866(
                            c_77493202.m_16874573(TraversalP.Mu.f_62211163).orElseThrow(IllegalArgumentException::new)
                        );
                        return c_43185448.m_41991299(
                            object -> C_16692459.m_80240729(c_16692459.m_91473050(), object),
                            traversal.m_23089869(c_43185448, c_84040674).apply((S)c_16692459.m_43755248())
                        );
                    }
                };
            }

            Map<K, C_50967849<?>> map2 = this.f_29279558
                .entrySet()
                .stream()
                .map(entry -> C_16692459.m_80240729(entry.getKey(), map.containsKey(entry.getKey()) ? map.get(entry.getKey()).m_21889140() : entry.getValue()))
                .collect(Collectors.toMap(C_16692459::m_91473050, C_16692459::m_43755248));
            return C_24124181.m_30981803(
                new C_77493202<>(typeToken, this, C_17592268.m_74053374(this.f_82886366, this.f_97282063, map2), c_50967849, c_509678492, optic)
            );
        }

        private <S, T, FT, FR> C_77493202<C_16692459<K, ?>, C_16692459<K, ?>, FT, FR> m_70661949(
            C_57879492.C_86853855<K> c_86853855, K object, C_77493202<S, T, FT, FR> c_77493202
        ) {
            return C_77493202.m_01444903(c_86853855, object, c_77493202.m_56697986(), c_77493202.m_21889140()).m_24769189(c_77493202);
        }

        @Override
        public Optional<C_57879492.C_86853855<?>> m_16225006(String string, int i) {
            return Objects.equals(string, this.f_82886366) ? Optional.of(this) : Optional.empty();
        }

        @Override
        public Optional<C_50967849<?>> m_96797657(int i) {
            return this.f_29279558
                .values()
                .stream()
                .map(c_50967849 -> c_50967849.m_96797657(i))
                .filter(Optional::isPresent)
                .findFirst()
                .flatMap(Function.identity());
        }

        @Override
        public boolean m_26727293(Object object, boolean bl) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof C_57879492.C_86853855)) {
                return false;
            }

            C_57879492.C_86853855<?> c_86853855 = (C_57879492.C_86853855<?>)object;
            if (!Objects.equals(this.f_82886366, c_86853855.f_82886366)) {
                return false;
            }

            if (this.f_97282063.m_26727293(c_86853855.f_97282063, bl)
                || this.f_97282063 == C_17592268.m_63249335() && c_86853855.f_97282063 == C_17592268.m_73240577()
                || this.f_97282063 == C_17592268.m_73240577() && c_86853855.f_97282063 == C_17592268.m_63249335()) {
                if (this.f_29279558.size() != c_86853855.f_29279558.size()) {
                    return false;
                }

                for (Entry<K, C_50967849<?>> entry : this.f_29279558.entrySet()) {
                    if (!entry.getValue().m_26727293(c_86853855.f_29279558.get(entry.getKey()), bl)) {
                        return false;
                    }
                }

                return true;
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return this.f_87008388;
        }

        @Override
        public String toString() {
            return "TaggedChoiceType[" + this.f_82886366 + ", " + Joiner.on(", \n").withKeyValueSeparator(" -> ").join(this.f_29279558) + "]\n";
        }

        public String m_29573634() {
            return this.f_82886366;
        }

        public C_50967849<K> m_13373213() {
            return this.f_97282063;
        }

        public boolean m_18331325(K object) {
            return this.f_29279558.containsKey(object);
        }

        public Map<K, C_50967849<?>> m_49908730() {
            return this.f_29279558;
        }

        static final class C_04297015<K> implements Function<C_30519644<?>, C_84040674<C_16692459<K, ?>, C_16692459<K, ?>>> {
            private final Map<K, ? extends C_14068168<?, ?>> f_76045919;

            public C_04297015(Map<K, ? extends C_14068168<?, ?>> map) {
                this.f_76045919 = map;
            }

            public C_84040674<C_16692459<K, ?>, C_16692459<K, ?>> apply(C_30519644<?> c_30519644) {
                return c_16692459 -> {
                    C_14068168<?, ?> c_14068168 = (C_14068168<?, ?>)this.f_76045919.get(c_16692459.m_91473050());
                    return c_14068168 == null ? c_16692459 : this.m_09369500(c_30519644, c_16692459, c_14068168);
                };
            }

            private <A, B> C_16692459<K, B> m_09369500(C_30519644<?> c_30519644, C_16692459<K, ?> c_16692459, C_14068168<A, B> c_14068168) {
                return c_16692459.m_12029887(object -> Optics.m_12628033(c_14068168.m_17381176().m_03897081().m_09478259().apply(c_30519644)).apply((A)object));
            }

            @Override
            public boolean equals(Object object) {
                if (this == object) {
                    return true;
                } else if (object != null && this.getClass() == object.getClass()) {
                    C_57879492.C_86853855.C_04297015<?> c_04297015 = (C_57879492.C_86853855.C_04297015<?>)object;
                    return Objects.equals(this.f_76045919, c_04297015.f_76045919);
                } else {
                    return false;
                }
            }

            @Override
            public int hashCode() {
                return Objects.hash(this.f_76045919);
            }
        }
    }
}

