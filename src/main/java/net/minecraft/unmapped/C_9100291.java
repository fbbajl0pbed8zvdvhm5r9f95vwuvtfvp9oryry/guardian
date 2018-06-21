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

public final class C_9100291<K> implements C_4932706 {
    private static final Logger f_1650444 = LogManager.getLogger();
    private final String f_8721858;
    private final C_9475358<K> f_6551142;
    private final Map<K, C_4932706> f_6773167;
    private final Map<C_3327223<C_5898693, Integer>, C_9475358<?>> f_5122569 = Maps.newHashMap();
    private final int f_0201018;

    public C_9100291(String string, C_9475358<K> c_9475358, Map<K, C_4932706> map) {
        this.f_8721858 = string;
        this.f_6551142 = c_9475358;
        this.f_6773167 = map;
        this.f_0201018 = map.values().stream().mapToInt(C_4932706::m_8476351).max().orElse(0);
    }

    @Override
    public int m_8476351() {
        return this.f_0201018;
    }

    @Override
    public C_5898693 m_7227092(C_5898693 c_5898693) {
        return i -> this.f_5122569
            .computeIfAbsent(
                C_3327223.m_4516495(c_5898693, i),
                c_3327223 -> C_3580359.m_7184550(
                    this.f_8721858,
                    this.f_6551142,
                    this.f_6773167
                        .entrySet()
                        .stream()
                        .map(
                            entry -> C_3327223.m_4516495(
                                entry.getKey(), entry.getValue().m_7227092((C_5898693)c_3327223.m_1278000()).apply((Integer)c_3327223.m_2074969())
                            )
                        )
                        .collect(Collectors.toMap(C_3327223::m_1278000, C_3327223::m_2074969))
                )
            );
    }

    @Override
    public <A, B> C_4820199<A, B> m_8351830(C_4820199<A, B> c_4820199, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntFunction<C_6024409<?, ?>> m_4562459(C_5898693 c_5898693, IntFunction<C_6024409<?, ?>> intFunction) {
        return i -> {
            C_6024409<C_3327223<K, ?>, C_3327223<K, ?>> c_6024409 = C_6024409.m_9107684((C_9100291.C_1267420)this.m_7227092(c_5898693).apply(i));

            for (Entry<K, C_4932706> entry : this.f_6773167.entrySet()) {
                C_6024409<?, ?> c_60244092 = entry.getValue().m_4562459(c_5898693, intFunction).apply(i);
                c_6024409 = C_9100291.C_1267420.m_8903496(entry.getKey(), (C_9100291.C_1267420<K>)c_6024409.m_3758623().m_5158306(), c_60244092)
                    .m_2705785(c_6024409);
            }

            return c_6024409;
        };
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_9100291)) {
            return false;
        }

        C_9100291<?> c_9100291 = (C_9100291<?>)object;
        return Objects.equals(this.f_8721858, c_9100291.f_8721858)
            && Objects.equals(this.f_6551142, c_9100291.f_6551142)
            && Objects.equals(this.f_6773167, c_9100291.f_6773167);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_8721858, this.f_6551142, this.f_6773167);
    }

    @Override
    public String toString() {
        return "TaggedChoice[" + this.f_8721858 + ", " + Joiner.on(", ").withKeyValueSeparator(" -> ").join(this.f_6773167) + "]";
    }

    public static final class C_1267420<K> extends C_9475358<C_3327223<K, ?>> {
        private final String f_3551814;
        private final C_9475358<K> f_6851339;
        protected final Map<K, C_9475358<?>> f_2237149;
        private final int f_4726822;

        public C_1267420(String string, C_9475358<K> c_9475358, Map<K, C_9475358<?>> map) {
            this.f_3551814 = string;
            this.f_6851339 = c_9475358;
            this.f_2237149 = map;
            this.f_4726822 = Objects.hash(string, c_9475358, map);
        }

        @Override
        public C_6024409<C_3327223<K, ?>, ?> m_7956469(C_6383824 c_6383824, boolean bl) {
            Map<K, ? extends C_6024409<?, ?>> map = this.f_2237149
                .entrySet()
                .stream()
                .map(entry -> c_6383824.m_7927086(entry.getValue()).map(c_6024409 -> C_3327223.m_4516495((K)entry.getKey(), c_6024409)))
                .filter(optional -> optional.isPresent() && !Objects.equals(optional.get().m_2074969().m_3758623().m_7649838(), C_9972680.m_9652410()))
                .map(Optional::get)
                .collect(Collectors.toMap(C_3327223::m_1278000, C_3327223::m_2074969));
            if (map.isEmpty()) {
                return C_6024409.m_9107684(this);
            }

            if (map.size() == 1) {
                Entry<K, ? extends C_6024409<?, ?>> entry = map.entrySet().iterator().next();
                return m_8903496(entry.getKey(), this, (C_6024409<?, ?>)entry.getValue());
            }

            Map<K, C_9475358<?>> map2 = Maps.newHashMap(this.f_2237149);
            BitSet bitSet = new BitSet();

            for (Entry<K, ? extends C_6024409<?, ?>> entry2 : map.entrySet()) {
                map2.put(entry2.getKey(), entry2.getValue().m_3758623().m_5158306());
                bitSet.or(entry2.getValue().m_9722118());
            }

            return C_6024409.m_3473324(
                C_2344460.m_9013576(
                    this,
                    C_3580359.m_7184550(this.f_3551814, this.f_6851339, map2),
                    C_9972680.m_0236570("TaggedChoiceTypeRewriteResult " + map.size(), new C_9100291.C_1267420.C_7038812<>(map))
                ),
                bitSet
            );
        }

        public static <K, FT, FR> C_6024409<C_3327223<K, ?>, C_3327223<K, ?>> m_8903496(K object, C_9100291.C_1267420<K> c_1267420, C_6024409<FT, FR> c_6024409) {
            return C_9475358.m_7047252(
                c_1267420, c_6024409, C_5119210.m_0178185(c_1267420, object, c_6024409.m_3758623().m_5056772(), c_6024409.m_3758623().m_5158306())
            );
        }

        @Override
        public C_4932706 m_3750427() {
            return C_3580359.m_2718326(
                this.f_3551814,
                this.f_6851339,
                this.f_2237149
                    .entrySet()
                    .stream()
                    .map(entry -> C_3327223.m_4516495(entry.getKey(), entry.getValue().m_0749758()))
                    .collect(Collectors.toMap(C_3327223::m_1278000, C_3327223::m_2074969))
            );
        }

        @Override
        public <T> C_3327223<T, Optional<C_3327223<K, ?>>> m_8207017(C_8785082<T> c_8785082, T object) {
            Optional<Map<T, T>> optional = c_8785082.m_6858287(object);
            if (optional.isPresent()) {
                Map<T, T> map = optional.get();
                T object2 = c_8785082.m_2177288(this.f_3551814);
                if (map.containsKey(object2)) {
                    Optional<K> optional2 = this.f_6851339.m_8207017(c_8785082, map.get(object2)).m_2074969();
                    if (optional2.isPresent() && this.f_2237149.containsKey(optional2.get())) {
                        return this.f_2237149
                            .get(optional2.get())
                            .m_8207017(c_8785082, object)
                            .m_2027688(optional2x -> optional2x.map(objectx -> C_3327223.m_4516495(optional2.get(), objectx)));
                    }

                    if (SharedConstants.isDevelopment) {
                        throw new IllegalArgumentException("Unsupported key: " + optional2.get() + " in " + this);
                    }

                    C_9100291.f_1650444.warn("Unsupported key: {} in {}", optional2.get(), this);
                    return C_3327223.m_4516495(object, Optional.empty());
                }
            }

            return C_3327223.m_4516495(object, Optional.empty());
        }

        public <T> T m_7349089(C_8785082<T> c_8785082, T object, C_3327223<K, ?> c_3327223) {
            if (!this.f_2237149.containsKey(c_3327223.m_1278000())) {
                throw new IllegalArgumentException("Unsupported key: " + c_3327223.m_1278000() + " in " + this);
            }

            C_9475358<?> c_9475358 = this.f_2237149.get(c_3327223.m_1278000());
            return this.m_4650461(c_8785082, c_9475358, c_3327223.m_1278000(), c_3327223.m_2074969(), object);
        }

        private <T, A> T m_4650461(C_8785082<T> c_8785082, C_9475358<A> c_9475358, K object, Object object2, T object3) {
            return c_8785082.m_1134959(
                c_9475358.m_7349089(c_8785082, object3, (A)object2),
                c_8785082.m_2177288(this.f_3551814),
                this.f_6851339.m_7349089(c_8785082, c_8785082.m_9182428(), object)
            );
        }

        @Override
        public Optional<C_9475358<?>> m_5412115(String string) {
            return this.f_2237149
                .values()
                .stream()
                .map(c_9475358 -> c_9475358.m_5412115(string))
                .filter(Optional::isPresent)
                .findFirst()
                .flatMap(Function.identity());
        }

        @Override
        public Optional<C_3327223<K, ?>> m_3233261(C_8785082<?> c_8785082) {
            return this.f_2237149
                .entrySet()
                .stream()
                .map(entry -> entry.getValue().m_3233261(c_8785082).map(object -> C_3327223.m_4516495(entry.getKey(), object)))
                .filter(Optional::isPresent)
                .findFirst()
                .flatMap(Function.identity())
                .map(c_3327223 -> (C_3327223<K, ?>)c_3327223);
        }

        public Optional<C_2062529<C_3327223<K, ?>>> m_3913581(C_8785082<?> c_8785082, K object, Object object2) {
            return !this.f_2237149.containsKey(object) ? Optional.empty() : Optional.of(new C_2062529<>(this, c_8785082, C_3327223.m_4516495(object, object2)));
        }

        @Override
        public <FT, FR> C_6158535<C_5119210<C_3327223<K, ?>, ?, FT, FR>, C_9475358.C_6975227> m_3731442(
            C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
        ) {
            final Map<K, ? extends C_5119210<?, ?, FT, FR>> map = this.f_2237149
                .entrySet()
                .stream()
                .map(entry -> C_3327223.m_4516495(entry.getKey(), entry.getValue().m_2851062(c_9475358, c_94753582, c_4257505, bl)))
                .filter(c_3327223 -> c_3327223.m_2074969().m_7921583().isPresent())
                .map(c_3327223 -> c_3327223.m_2027688(c_6158535 -> c_6158535.m_7921583().get()))
                .collect(Collectors.toMap(C_3327223::m_1278000, C_3327223::m_2074969));
            if (map.isEmpty()) {
                return C_6158535.m_8444405(new C_9475358.C_6975227("Not found in any choices"));
            }

            if (map.size() == 1) {
                Entry<K, ? extends C_5119210<?, ?, FT, FR>> entry = map.entrySet().iterator().next();
                return C_6158535.m_2008699(this.m_2072202(this, entry.getKey(), (C_5119210<?, ?, FT, FR>)entry.getValue()));
            }

            Set set = Sets.newHashSet();
            map.values().forEach(c_5119210 -> set.addAll(c_5119210.m_1043375()));
            Optic<?, C_3327223<K, ?>, C_3327223<K, ?>, FT, FR> optic;
            TypeToken typeToken;
            if (C_5119210.m_1612411(set, Cartesian.Mu.f_6357125) && map.size() == this.f_2237149.size()) {
                typeToken = Cartesian.Mu.f_6357125;
                optic = new Lens<C_3327223<K, ?>, C_3327223<K, ?>, FT, FR>() {
                    public FT m_3439948(C_3327223<K, ?> c_3327223) {
                        C_5119210<?, ?, FT, FR> c_5119210 = (C_5119210<?, ?, FT, FR>)map.get(c_3327223.m_1278000());
                        return (FT)this.m_2118647(c_3327223, c_5119210);
                    }

                    private <S, T> FT m_2118647(C_3327223<K, ?> c_3327223, C_5119210<S, T, FT, FR> c_5119210) {
                        return Optics.m_0439067(c_5119210.m_3990808(Cartesian.Mu.f_6357125).orElseThrow(IllegalArgumentException::new))
                            .m_3439948((S)c_3327223.m_2074969());
                    }

                    public C_3327223<K, ?> m_0157002(FR object, C_3327223<K, ?> c_3327223) {
                        C_5119210<?, ?, FT, FR> c_5119210 = (C_5119210<?, ?, FT, FR>)map.get(c_3327223.m_1278000());
                        return this.m_1751736(object, c_3327223, c_5119210);
                    }

                    private <S, T> C_3327223<K, ?> m_1751736(FR object, C_3327223<K, ?> c_3327223, C_5119210<S, T, FT, FR> c_5119210) {
                        return C_3327223.m_4516495(
                            c_3327223.m_1278000(),
                            Optics.m_0439067(c_5119210.m_3990808(Cartesian.Mu.f_6357125).orElseThrow(IllegalArgumentException::new))
                                .m_0157002(object, (S)c_3327223.m_2074969())
                        );
                    }
                };
            } else if (C_5119210.m_1612411(set, AffineP.Mu.f_3634673)) {
                typeToken = AffineP.Mu.f_3634673;
                optic = new Affine<C_3327223<K, ?>, C_3327223<K, ?>, FT, FR>() {
                    public C_6158535<C_3327223<K, ?>, FT> m_7668423(C_3327223<K, ?> c_3327223) {
                        if (!map.containsKey(c_3327223.m_1278000())) {
                            return C_6158535.m_2008699(c_3327223);
                        }

                        C_5119210<?, ?, FT, FR> c_5119210 = (C_5119210<?, ?, FT, FR>)map.get(c_3327223.m_1278000());
                        return this.m_9832974(c_3327223, c_5119210);
                    }

                    private <S, T> C_6158535<C_3327223<K, ?>, FT> m_9832974(C_3327223<K, ?> c_3327223, C_5119210<S, T, FT, FR> c_5119210) {
                        return Optics.m_0231014(c_5119210.m_3990808(AffineP.Mu.f_3634673).orElseThrow(IllegalArgumentException::new))
                            .m_7668423((S)c_3327223.m_2074969())
                            .m_4062417(object -> C_3327223.m_4516495(c_3327223.m_1278000(), object));
                    }

                    public C_3327223<K, ?> m_6192083(FR object, C_3327223<K, ?> c_3327223) {
                        if (!map.containsKey(c_3327223.m_1278000())) {
                            return c_3327223;
                        }

                        C_5119210<?, ?, FT, FR> c_5119210 = (C_5119210<?, ?, FT, FR>)map.get(c_3327223.m_1278000());
                        return this.m_7582906(object, c_3327223, c_5119210);
                    }

                    private <S, T> C_3327223<K, ?> m_7582906(FR object, C_3327223<K, ?> c_3327223, C_5119210<S, T, FT, FR> c_5119210) {
                        return C_3327223.m_4516495(
                            c_3327223.m_1278000(),
                            Optics.m_0231014(c_5119210.m_3990808(AffineP.Mu.f_3634673).orElseThrow(IllegalArgumentException::new))
                                .m_6192083(object, (S)c_3327223.m_2074969())
                        );
                    }
                };
            } else {
                if (!C_5119210.m_1612411(set, TraversalP.Mu.f_4082553)) {
                    throw new IllegalStateException("Could not merge TaggedChoiceType optics, unknown bound: " + Arrays.toString(set.toArray()));
                }

                typeToken = TraversalP.Mu.f_4082553;
                optic = new Traversal<C_3327223<K, ?>, C_3327223<K, ?>, FT, FR>() {
                    @Override
                    public <F> C_7644056<C_3327223<K, ?>, C_5938125<F, C_3327223<K, ?>>> m_8712408(
                        C_5045468<F, ?> c_5045468, C_7644056<FT, C_5938125<F, FR>> c_7644056
                    ) {
                        return c_3327223 -> {
                            if (!map.containsKey(c_3327223.m_1278000())) {
                                return c_5045468.m_4686877(c_3327223);
                            }

                            C_5119210<?, ?, FT, FR> c_5119210 = (C_5119210<?, ?, FT, FR>)map.get(c_3327223.m_1278000());
                            return this.m_7294982(c_5045468, c_7644056, c_3327223, c_5119210);
                        };
                    }

                    private <S, T, F> C_5938125<F, C_3327223<K, ?>> m_7294982(
                        C_5045468<F, ?> c_5045468, C_7644056<FT, C_5938125<F, FR>> c_7644056, C_3327223<K, ?> c_3327223, C_5119210<S, T, FT, FR> c_5119210
                    ) {
                        Traversal<S, T, FT, FR> traversal = Optics.m_2863695(
                            c_5119210.m_3990808(TraversalP.Mu.f_4082553).orElseThrow(IllegalArgumentException::new)
                        );
                        return c_5045468.m_7248180(
                            object -> C_3327223.m_4516495(c_3327223.m_1278000(), object),
                            traversal.m_8712408(c_5045468, c_7644056).apply((S)c_3327223.m_2074969())
                        );
                    }
                };
            }

            Map<K, C_9475358<?>> map2 = this.f_2237149
                .entrySet()
                .stream()
                .map(entry -> C_3327223.m_4516495(entry.getKey(), map.containsKey(entry.getKey()) ? map.get(entry.getKey()).m_4240683() : entry.getValue()))
                .collect(Collectors.toMap(C_3327223::m_1278000, C_3327223::m_2074969));
            return C_6158535.m_2008699(
                new C_5119210<>(typeToken, this, C_3580359.m_7184550(this.f_3551814, this.f_6851339, map2), c_9475358, c_94753582, optic)
            );
        }

        private <S, T, FT, FR> C_5119210<C_3327223<K, ?>, C_3327223<K, ?>, FT, FR> m_2072202(
            C_9100291.C_1267420<K> c_1267420, K object, C_5119210<S, T, FT, FR> c_5119210
        ) {
            return C_5119210.m_0178185(c_1267420, object, c_5119210.m_7823528(), c_5119210.m_4240683()).m_9597593(c_5119210);
        }

        @Override
        public Optional<C_9100291.C_1267420<?>> m_6137936(String string, int i) {
            return Objects.equals(string, this.f_3551814) ? Optional.of(this) : Optional.empty();
        }

        @Override
        public Optional<C_9475358<?>> m_9558799(int i) {
            return this.f_2237149
                .values()
                .stream()
                .map(c_9475358 -> c_9475358.m_9558799(i))
                .filter(Optional::isPresent)
                .findFirst()
                .flatMap(Function.identity());
        }

        @Override
        public boolean m_4705506(Object object, boolean bl) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof C_9100291.C_1267420)) {
                return false;
            }

            C_9100291.C_1267420<?> c_1267420 = (C_9100291.C_1267420<?>)object;
            if (!Objects.equals(this.f_3551814, c_1267420.f_3551814)) {
                return false;
            }

            if (this.f_6851339.m_4705506(c_1267420.f_6851339, bl)
                || this.f_6851339 == C_3580359.m_5109893() && c_1267420.f_6851339 == C_3580359.m_0433448()
                || this.f_6851339 == C_3580359.m_0433448() && c_1267420.f_6851339 == C_3580359.m_5109893()) {
                if (this.f_2237149.size() != c_1267420.f_2237149.size()) {
                    return false;
                }

                for (Entry<K, C_9475358<?>> entry : this.f_2237149.entrySet()) {
                    if (!entry.getValue().m_4705506(c_1267420.f_2237149.get(entry.getKey()), bl)) {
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
            return this.f_4726822;
        }

        @Override
        public String toString() {
            return "TaggedChoiceType[" + this.f_3551814 + ", " + Joiner.on(", \n").withKeyValueSeparator(" -> ").join(this.f_2237149) + "]\n";
        }

        public String m_0999947() {
            return this.f_3551814;
        }

        public C_9475358<K> m_8659026() {
            return this.f_6851339;
        }

        public boolean m_6137768(K object) {
            return this.f_2237149.containsKey(object);
        }

        public Map<K, C_9475358<?>> m_9153264() {
            return this.f_2237149;
        }

        static final class C_7038812<K> implements Function<C_8785082<?>, C_7644056<C_3327223<K, ?>, C_3327223<K, ?>>> {
            private final Map<K, ? extends C_6024409<?, ?>> f_3570909;

            public C_7038812(Map<K, ? extends C_6024409<?, ?>> map) {
                this.f_3570909 = map;
            }

            public C_7644056<C_3327223<K, ?>, C_3327223<K, ?>> apply(C_8785082<?> c_8785082) {
                return c_3327223 -> {
                    C_6024409<?, ?> c_6024409 = (C_6024409<?, ?>)this.f_3570909.get(c_3327223.m_1278000());
                    return c_6024409 == null ? c_3327223 : this.m_7737828(c_8785082, c_3327223, c_6024409);
                };
            }

            private <A, B> C_3327223<K, B> m_7737828(C_8785082<?> c_8785082, C_3327223<K, ?> c_3327223, C_6024409<A, B> c_6024409) {
                return c_3327223.m_2027688(object -> Optics.m_1666121(c_6024409.m_3758623().m_7649838().m_7392724().apply(c_8785082)).apply((A)object));
            }

            @Override
            public boolean equals(Object object) {
                if (this == object) {
                    return true;
                } else if (object != null && this.getClass() == object.getClass()) {
                    C_9100291.C_1267420.C_7038812<?> c_7038812 = (C_9100291.C_1267420.C_7038812<?>)object;
                    return Objects.equals(this.f_3570909, c_7038812.f_3570909);
                } else {
                    return false;
                }
            }

            @Override
            public int hashCode() {
                return Objects.hash(this.f_3570909);
            }
        }
    }
}

