package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.BitSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.util.Utils;
import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.Optics;
import org.apache.commons.lang3.ObjectUtils;

public interface C_1141128 {
    <A> Optional<? extends C_7869828<A>> m_9793668(C_9475358<A> c_9475358, C_7869828<A> c_7869828);

    default <A, B> Optional<C_2344460<A, B>> m_2322962(C_2344460<A, B> c_2344460) {
        return this.m_9793668(c_2344460.m_6765976(), c_2344460.m_7649838())
            .map(c_7869828 -> C_2344460.m_9013576(c_2344460.m_5056772(), c_2344460.m_5158306(), (C_7869828<C_0991312<Object, A, B>>)c_7869828));
    }

    default <A, B> C_2344460<A, B> m_9410396(C_2344460<A, B> c_2344460) {
        return Utils.m_3498235(this.m_2322962(c_2344460), c_2344460);
    }

    static C_1141128 m_9186363(List<Supplier<C_1141128>> list) {
        return new C_1141128.C_5665625(list);
    }

    static C_1141128 m_2318459(C_1141128 c_1141128, C_1141128 c_11411282) {
        return new C_1141128.C_4134622(c_1141128, () -> c_11411282);
    }

    static C_1141128 m_7171960(C_1141128 c_1141128, Supplier<C_1141128> supplier) {
        return new C_1141128.C_4134622(c_1141128, supplier);
    }

    static C_1141128 m_7215177(C_1141128 c_1141128) {
        return new C_1141128.C_9360959(c_1141128);
    }

    static C_1141128 m_0142575(C_1141128 c_1141128) {
        return m_7171960(c_1141128, () -> m_7215177(m_0142575(c_1141128)));
    }

    static C_1141128 m_2133069(C_1141128 c_1141128) {
        return new C_1141128.C_5309350(c_1141128);
    }

    interface C_0209752 extends C_1141128 {
        @Override
        default <A> Optional<? extends C_7869828<A>> m_9793668(C_9475358<A> c_9475358, C_7869828<A> c_7869828) {
            if (c_7869828 instanceof C_3623414) {
                C_3623414<?, ?, ?> c_3623414 = (C_3623414<?, ?, ?>)c_7869828;
                C_7869828 c_78698282 = c_3623414.f_8700902;
                C_7869828 c_78698283 = c_3623414.f_9930783;
                if (c_78698282 instanceof C_3623414) {
                    C_3623414<?, ?, ?> c_36234142 = (C_3623414<?, ?, ?>)c_78698282;
                    return this.m_8877899(c_9475358, c_3623414.f_6811561, c_36234142.f_9930783, c_3623414.f_9930783).map(c_7869828x -> {
                        if (c_7869828x instanceof C_3623414) {
                            C_3623414<?, ?, ?> c_36234142x = (C_3623414<?, ?, ?>)c_7869828x;
                            return m_0166652(c_36234142x, c_36234142);
                        } else {
                            return m_0669722(c_36234142, c_7869828x);
                        }
                    });
                } else if (c_78698283 instanceof C_3623414) {
                    C_3623414<?, ?, ?> c_36234143 = (C_3623414<?, ?, ?>)c_78698283;
                    return this.m_8877899(c_9475358, c_3623414.f_6811561, c_3623414.f_8700902, c_36234143.f_8700902).map(c_7869828x -> {
                        if (c_7869828x instanceof C_3623414) {
                            C_3623414<?, ?, ?> c_36234142 = (C_3623414<?, ?, ?>)c_7869828x;
                            return m_9708339(c_36234143, c_36234142);
                        } else {
                            return m_7002250(c_7869828x, c_36234143);
                        }
                    });
                } else {
                    return (Optional<? extends C_7869828<A>>)this.m_8877899(c_9475358, c_3623414.f_6811561, c_3623414.f_8700902, c_3623414.f_9930783);
                }
            } else {
                return Optional.empty();
            }
        }

        static <A, B, C, D> C_7869828<D> m_7002250(C_7869828<?> c_7869828, C_3623414<A, B, C> c_3623414) {
            return new C_3623414<>(c_3623414.f_6811561, (C_7869828<C_0991312<Object, B, C>>)c_7869828, c_3623414.f_9930783);
        }

        static <A, B, C, D> C_7869828<D> m_0669722(C_3623414<A, B, C> c_3623414, C_7869828<?> c_7869828) {
            return new C_3623414<>(c_3623414.f_6811561, c_3623414.f_8700902, (C_7869828<C_0991312<Object, A, B>>)c_7869828);
        }

        static <A, B, C, D, E> C_7869828<E> m_0166652(C_3623414<A, B, C> c_3623414, C_3623414<?, ?, D> c_36234142) {
            C_3623414<A, C, D> c_36234143 = (C_3623414<A, C, D>)c_36234142;
            return new C_3623414<>(c_3623414.f_6811561, new C_3623414<>(c_36234143.f_6811561, c_36234143.f_8700902, c_3623414.f_8700902), c_3623414.f_9930783);
        }

        static <A, B, C, D, E> C_7869828<E> m_9708339(C_3623414<A, B, D> c_3623414, C_3623414<?, C, ?> c_36234142) {
            C_3623414<B, C, D> c_36234143 = (C_3623414<B, C, D>)c_36234142;
            return new C_3623414<>(
                c_36234143.f_6811561,
                c_36234143.f_8700902,
                new C_3623414<>(
                    (C_9475358<C>)c_3623414.f_6811561,
                    (C_7869828<C_0991312<Object, C, C>>)c_36234143.f_9930783,
                    (C_7869828<C_0991312<Object, A, C>>)c_3623414.f_9930783
                )
            );
        }

        <A> Optional<? extends C_7869828<?>> m_8877899(
            C_9475358<A> c_9475358,
            C_9475358<?> c_94753582,
            C_7869828<? extends C_0991312<Object, ?, ?>> c_7869828,
            C_7869828<? extends C_0991312<Object, ?, ?>> c_78698282
        );
    }

    enum C_2697131 implements C_1141128 {
        f_9486745;

        @Override
        public <A> Optional<? extends C_7869828<A>> m_9793668(C_9475358<A> c_9475358, C_7869828<A> c_7869828) {
            if (c_7869828 instanceof C_6381892) {
                C_6381892<?, A> c_6381892 = (C_6381892<?, A>)c_7869828;
                C_7869828 c_78698282 = c_6381892.f_9216886;
                if (c_78698282 instanceof C_1112474 && Objects.equals(c_6381892.f_4171541, C_9972680.m_9652410())) {
                    return Optional.of(C_9972680.m_9652410());
                }
            }

            return Optional.empty();
        }
    }

    enum C_2983608 implements C_1141128.C_0209752 {
        f_8855898;

        @Override
        public <A> Optional<? extends C_7869828<?>> m_8877899(
            C_9475358<A> c_9475358,
            C_9475358<?> c_94753582,
            C_7869828<? extends C_0991312<Object, ?, ?>> c_7869828,
            C_7869828<? extends C_0991312<Object, ?, ?>> c_78698282
        ) {
            if (c_7869828 instanceof C_4966589 && c_78698282 instanceof C_4966589) {
                C_4966589<?, ?> c_4966589 = (C_4966589<?, ?>)c_7869828;
                C_4966589<?, ?> c_49665892 = (C_4966589<?, ?>)c_78698282;
                C_2647136 c_2647136 = c_4966589.f_2569669.m_9652614();
                if (Objects.equals(c_2647136, c_49665892.f_2569669.m_9652614()) && c_4966589.f_2185797 == c_49665892.f_2185797) {
                    List<C_6024409<?, ?>> list = Lists.newArrayList();
                    BitSet bitSet = new BitSet(c_2647136.m_6381535());
                    BitSet bitSet2 = new BitSet(c_2647136.m_6381535());

                    for (int i = 0; i < c_2647136.m_6381535(); i++) {
                        C_6024409<?, ?> c_6024409 = c_4966589.f_6250351.m_9321479(i);
                        C_6024409<?, ?> c_60244092 = c_49665892.f_6250351.m_9321479(i);
                        boolean bl = Objects.equals(C_1141128.C_3576784.f_0935417.m_9410396(c_6024409.m_3758623()).m_7649838(), C_9972680.m_9652410());
                        boolean bl2 = Objects.equals(c_60244092.m_3758623().m_7649838(), C_9972680.m_9652410());
                        bitSet.set(i, !bl);
                        bitSet2.set(i, !bl2);
                    }

                    BitSet bitSet3 = ObjectUtils.clone(bitSet);
                    bitSet3.or(bitSet2);

                    for (int j = 0; j < c_2647136.m_6381535(); j++) {
                        C_6024409<?, ?> c_60244093 = c_4966589.f_6250351.m_9321479(j);
                        C_6024409<?, ?> c_60244094 = c_49665892.f_6250351.m_9321479(j);
                        C_7869828<?> c_78698283 = C_1141128.C_3576784.f_0935417.m_9410396(c_60244093.m_3758623()).m_7649838();
                        boolean bl3 = Objects.equals(c_78698283, C_9972680.m_9652410());
                        if (c_60244093.m_9722118().intersects(bitSet2) || c_60244094.m_9722118().intersects(bitSet)) {
                            return Optional.empty();
                        }

                        C_7869828 c_78698284;
                        if (bl3) {
                            c_78698284 = C_9972680.m_9652410();
                        } else {
                            if (!(c_78698283 instanceof C_3623414)) {
                                return Optional.empty();
                            }

                            C_3623414<?, ?, ?> c_3623414 = (C_3623414<?, ?, ?>)c_78698283;
                            if (!Objects.equals(c_3623414.f_9930783, C_9972680.m_4693783(c_2647136.apply(j)))) {
                                return Optional.empty();
                            }

                            c_78698284 = c_3623414.f_8700902;
                        }

                        list.add(this.m_2614591(c_78698284, c_60244093.m_3758623().m_5158306(), bitSet3, c_60244094.m_3758623()));
                    }

                    C_2174296 c_2174296 = new C_4479128("Fused[" + c_4966589.f_6250351 + ", " + c_49665892.f_6250351 + "]", list);
                    return Optional.of(c_2647136.m_8250864(c_2174296).apply(c_4966589.f_2185797).m_3758623().m_7649838());
                }
            }

            return Optional.empty();
        }

        private <A, B, C> C_6024409<A, C> m_2614591(C_7869828<?> c_7869828, C_9475358<C> c_9475358, BitSet bitSet, C_2344460<A, B> c_2344460) {
            C_7869828 c_78698282 = C_9972680.m_1561507(c_2344460.m_5158306(), (C_7869828<C_0991312<Object, B, C>>)c_7869828, c_2344460.m_7649838());
            return new C_6024409<>(C_2344460.m_9013576(c_2344460.m_5056772(), c_9475358, c_78698282), bitSet);
        }
    }

    enum C_3576784 implements C_1141128 {
        f_0935417;

        @Override
        public <A> Optional<? extends C_7869828<A>> m_9793668(C_9475358<A> c_9475358, C_7869828<A> c_7869828) {
            if (c_7869828 instanceof C_3623414) {
                C_3623414<?, ?, ?> c_3623414 = (C_3623414<?, ?, ?>)c_7869828;
                C_7869828 c_78698282 = c_3623414.f_8700902;
                if (c_78698282 instanceof C_3623414) {
                    C_3623414<?, ?, ?> c_36234142 = (C_3623414<?, ?, ?>)c_78698282;
                    return m_4815393(c_3623414, c_36234142);
                }
            }

            return Optional.empty();
        }

        private static <A, B, C, D, E> Optional<C_7869828<E>> m_4815393(C_3623414<A, B, D> c_3623414, C_3623414<?, C, ?> c_36234142) {
            C_3623414<B, C, D> c_36234143 = (C_3623414<B, C, D>)c_36234142;
            return Optional.of(
                new C_3623414<>(
                    c_36234143.f_6811561,
                    c_36234143.f_8700902,
                    new C_3623414<>(
                        (C_9475358<C>)c_3623414.f_6811561,
                        (C_7869828<C_0991312<Object, C, C>>)c_36234143.f_9930783,
                        (C_7869828<C_0991312<Object, A, C>>)c_3623414.f_9930783
                    )
                )
            );
        }
    }

    enum C_3796585 implements C_1141128 {
        f_4693188;

        @Override
        public <A> Optional<? extends C_7869828<A>> m_9793668(C_9475358<A> c_9475358, C_7869828<A> c_7869828) {
            if (c_7869828 instanceof C_3623414) {
                C_3623414<?, ?, ?> c_3623414 = (C_3623414<?, ?, ?>)c_7869828;
                C_7869828 c_78698282 = c_3623414.f_8700902;
                C_7869828 c_78698283 = c_3623414.f_9930783;
                if (c_78698282 instanceof C_1112474 && c_78698283 instanceof C_1112474) {
                    C_1112474<?, ?, ?, ?, ?, ?> c_1112474 = (C_1112474<?, ?, ?, ?, ?, ?>)c_78698282;
                    C_1112474<?, ?, ?, ?, ?, ?> c_11124742 = (C_1112474<?, ?, ?, ?, ?, ?>)c_78698283;
                    if (Objects.equals(c_1112474.f_8288672, c_11124742.f_8288672)) {
                        return Optional.of(this.m_4612167(c_1112474, c_11124742));
                    }
                }
            }

            return Optional.empty();
        }

        private <R, P, Proof, X, Y, S, T, A, B> R m_4612167(C_1112474<?, ?, X, Y, ?, ?> c_1112474, C_1112474<P, Proof, S, T, A, B> c_11124742) {
            C_1112474<P, Proof, X, Y, S, T> c_11124743 = (C_1112474<P, Proof, X, Y, S, T>)c_1112474;
            return (R)C_9972680.<P, Proof, X, Y, A, B>m_5373674(c_11124743.f_7127851.m_8115087(c_11124742.f_7127851), c_11124742.f_8288672);
        }
    }

    final class C_4134622 implements C_1141128 {
        protected final C_1141128 f_9665304;
        protected final Supplier<C_1141128> f_3230276;

        public C_4134622(C_1141128 c_1141128, Supplier<C_1141128> supplier) {
            this.f_9665304 = c_1141128;
            this.f_3230276 = supplier;
        }

        @Override
        public <A> Optional<? extends C_7869828<A>> m_9793668(C_9475358<A> c_9475358, C_7869828<A> c_7869828) {
            Optional<? extends C_7869828<A>> optional = this.f_9665304.m_9793668(c_9475358, c_7869828);
            return optional.isPresent() ? optional : this.f_3230276.get().m_9793668(c_9475358, c_7869828);
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_1141128.C_4134622)) {
                return false;
            }

            C_1141128.C_4134622 c_4134622 = (C_1141128.C_4134622)object;
            return Objects.equals(this.f_9665304, c_4134622.f_9665304) && Objects.equals(this.f_3230276, c_4134622.f_3230276);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_9665304, this.f_3230276);
        }
    }

    final class C_5309350 implements C_1141128 {
        private final C_1141128 f_2473878;

        public C_5309350(C_1141128 c_1141128) {
            this.f_2473878 = c_1141128;
        }

        @Override
        public <A> Optional<? extends C_7869828<A>> m_9793668(C_9475358<A> c_9475358, C_7869828<A> c_7869828) {
            Optional<? extends C_7869828<A>> optional = Optional.of(c_7869828);

            while (true) {
                Optional<? extends C_7869828<A>> optional2 = optional.flatMap(
                    c_7869828x -> this.f_2473878.m_9793668(c_9475358, c_7869828x).map(c_7869828xx -> c_7869828xx)
                );
                if (!optional2.isPresent()) {
                    return optional;
                }

                optional = optional2;
            }
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_1141128.C_5309350 c_5309350 = (C_1141128.C_5309350)object;
                return Objects.equals(this.f_2473878, c_5309350.f_2473878);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_2473878);
        }
    }

    final class C_5665625 implements C_1141128 {
        private final List<Supplier<C_1141128>> f_0742053;

        public C_5665625(List<Supplier<C_1141128>> list) {
            this.f_0742053 = ImmutableList.copyOf(list);
        }

        @Override
        public <A> Optional<? extends C_7869828<A>> m_9793668(C_9475358<A> c_9475358, C_7869828<A> c_7869828) {
            Optional<? extends C_7869828<A>> optional = Optional.of(c_7869828);

            for (Supplier<C_1141128> supplier : this.f_0742053) {
                optional = optional.flatMap(c_7869828x -> supplier.get().m_9793668(c_9475358, c_7869828x));
            }

            return optional;
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_1141128.C_5665625)) {
                return false;
            }

            C_1141128.C_5665625 c_5665625 = (C_1141128.C_5665625)object;
            return Objects.equals(this.f_0742053, c_5665625.f_0742053);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_0742053);
        }
    }

    enum C_5881127 implements C_1141128 {
        f_4045655;

        @Override
        public <A> Optional<? extends C_7869828<A>> m_9793668(C_9475358<A> c_9475358, C_7869828<A> c_7869828) {
            if (c_7869828 instanceof C_6381892) {
                C_6381892<?, ?> c_6381892 = (C_6381892<?, ?>)c_7869828;
                if (c_6381892.f_4171541 instanceof C_6381892) {
                    C_6381892<?, ?> c_63818922 = (C_6381892<?, ?>)c_6381892.f_4171541;
                    return this.m_9701495(c_6381892, c_63818922);
                }
            }

            return Optional.empty();
        }

        private <A, B, C, D, E> Optional<? extends C_7869828<A>> m_9701495(C_6381892<D, E> c_6381892, C_6381892<B, C> c_63818922) {
            C_7869828<?> c_7869828 = c_63818922.f_9216886;
            return Optional.of(
                C_9972680.m_6810802(
                    C_9972680.m_1561507(
                        c_6381892.f_9846794, (C_7869828<C_0991312<Object, D, A>>)c_6381892.f_9216886, (C_7869828<C_0991312<Object, A, D>>)c_7869828
                    ),
                    (C_7869828<A>)c_63818922.f_4171541,
                    (C_9475358<A>)c_63818922.f_9846794
                )
            );
        }
    }

    enum C_6957510 implements C_1141128.C_0209752 {
        f_5163099;

        @Override
        public <A> Optional<? extends C_7869828<?>> m_8877899(
            C_9475358<A> c_9475358,
            C_9475358<?> c_94753582,
            C_7869828<? extends C_0991312<Object, ?, ?>> c_7869828,
            C_7869828<? extends C_0991312<Object, ?, ?>> c_78698282
        ) {
            if (c_7869828 instanceof C_6381892 && c_78698282 instanceof C_6381892) {
                C_6381892<?, ?> c_6381892 = (C_6381892<?, ?>)c_7869828;
                C_6381892<?, ?> c_63818922 = (C_6381892<?, ?>)c_78698282;
                C_7869828 c_78698283 = c_6381892.f_9216886;
                C_7869828 c_78698284 = c_63818922.f_9216886;
                if (c_78698283 instanceof C_1112474 && c_78698284 instanceof C_1112474) {
                    C_1112474<?, ?, ?, ?, ?, ?> c_1112474 = (C_1112474<?, ?, ?, ?, ?, ?>)c_78698283;
                    C_1112474<?, ?, ?, ?, ?, ?> c_11124742 = (C_1112474<?, ?, ?, ?, ?, ?>)c_78698284;
                    Optic<?, ?, ?, ?, ?> optic = c_1112474.f_7127851;

                    while (optic instanceof Optic.CompositionOptic) {
                        optic = ((Optic.CompositionOptic)optic).m_7178611();
                    }

                    Optic<?, ?, ?, ?, ?> optic2 = c_11124742.f_7127851;

                    while (optic2 instanceof Optic.CompositionOptic) {
                        optic2 = ((Optic.CompositionOptic)optic2).m_7178611();
                    }

                    if (Objects.equals(optic, Optics.m_8856405()) && Objects.equals(optic2, Optics.m_9839867())) {
                        C_1052491<?, ?> c_1052491 = (C_1052491<?, ?>)c_6381892.f_9846794;
                        C_1052491<?, ?> c_10524912 = (C_1052491<?, ?>)c_63818922.f_9846794;
                        return Optional.of(this.m_4425932(c_1052491, c_10524912, c_6381892, c_63818922));
                    }
                }
            }

            return Optional.empty();
        }

        private <R, A, A2, B, B2> R m_4425932(C_1052491<B, B2> c_1052491, C_1052491<A, A2> c_10524912, C_6381892<?, ?> c_6381892, C_6381892<?, ?> c_63818922) {
            return (R)C_9972680.m_1561507(C_3580359.m_4619582(c_10524912.m_3474347(), c_1052491.m_0268561()), c_63818922, c_6381892);
        }
    }

    enum C_8054877 implements C_1141128 {
        f_6196824;

        @Override
        public <A> Optional<? extends C_7869828<A>> m_9793668(C_9475358<A> c_9475358, C_7869828<A> c_7869828) {
            if (c_7869828 instanceof C_3623414) {
                C_3623414<?, ?, ?> c_3623414 = (C_3623414<?, ?, ?>)c_7869828;
                C_7869828 c_78698282 = c_3623414.f_9930783;
                if (c_78698282 instanceof C_3623414) {
                    C_3623414<?, ?, ?> c_36234142 = (C_3623414<?, ?, ?>)c_78698282;
                    return m_2128043(c_36234142, c_3623414);
                }
            }

            return Optional.empty();
        }

        private static <A, B, C, D, E> Optional<C_7869828<E>> m_2128043(C_3623414<A, B, C> c_3623414, C_3623414<?, ?, D> c_36234142) {
            C_3623414<A, C, D> c_36234143 = (C_3623414<A, C, D>)c_36234142;
            return Optional.of(
                new C_3623414<>(c_3623414.f_6811561, new C_3623414<>(c_36234143.f_6811561, c_36234143.f_8700902, c_3623414.f_8700902), c_3623414.f_9930783)
            );
        }
    }

    enum C_9332480 implements C_1141128.C_0209752 {
        f_8629380;

        @Override
        public <A> Optional<? extends C_7869828<?>> m_8877899(
            C_9475358<A> c_9475358,
            C_9475358<?> c_94753582,
            C_7869828<? extends C_0991312<Object, ?, ?>> c_7869828,
            C_7869828<? extends C_0991312<Object, ?, ?>> c_78698282
        ) {
            if (c_7869828 instanceof C_6381892 && c_78698282 instanceof C_6381892) {
                C_6381892<?, ?> c_6381892 = (C_6381892<?, ?>)c_7869828;
                C_6381892<?, ?> c_63818922 = (C_6381892<?, ?>)c_78698282;
                C_7869828 c_78698283 = c_6381892.f_9216886;
                C_7869828 c_78698284 = c_63818922.f_9216886;
                if (c_78698283 instanceof C_1112474 && c_78698284 instanceof C_1112474) {
                    C_1112474<?, ?, ?, ?, ?, ?> c_1112474 = (C_1112474<?, ?, ?, ?, ?, ?>)c_78698283;
                    C_1112474<?, ?, ?, ?, ?, ?> c_11124742 = (C_1112474<?, ?, ?, ?, ?, ?>)c_78698284;
                    Optic<?, ?, ?, ?, ?> optic = c_1112474.f_7127851;

                    while (optic instanceof Optic.CompositionOptic) {
                        optic = ((Optic.CompositionOptic)optic).m_7178611();
                    }

                    Optic<?, ?, ?, ?, ?> optic2 = c_11124742.f_7127851;

                    while (optic2 instanceof Optic.CompositionOptic) {
                        optic2 = ((Optic.CompositionOptic)optic2).m_7178611();
                    }

                    if (Objects.equals(optic, Optics.m_8615093()) && Objects.equals(optic2, Optics.m_9153489())) {
                        C_1052491<?, ?> c_1052491 = (C_1052491<?, ?>)c_6381892.f_9846794;
                        C_1052491<?, ?> c_10524912 = (C_1052491<?, ?>)c_63818922.f_9846794;
                        return Optional.of(this.m_2936162(c_1052491, c_10524912, c_6381892, c_63818922));
                    }
                }
            }

            return Optional.empty();
        }

        private <R, A, A2, B, B2> R m_2936162(C_1052491<B, B2> c_1052491, C_1052491<A, A2> c_10524912, C_6381892<?, ?> c_6381892, C_6381892<?, ?> c_63818922) {
            return (R)C_9972680.m_1561507(C_3580359.m_3054816(c_10524912.m_3474347(), c_1052491.m_0268561()), c_63818922, c_6381892);
        }
    }

    final class C_9360959 implements C_1141128 {
        private final C_1141128 f_8948456;

        public C_9360959(C_1141128 c_1141128) {
            this.f_8948456 = c_1141128;
        }

        @Override
        public <A> Optional<? extends C_7869828<A>> m_9793668(C_9475358<A> c_9475358, C_7869828<A> c_7869828) {
            return c_7869828.m_5880700(this.f_8948456, c_9475358);
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_1141128.C_9360959)) {
                return false;
            }

            C_1141128.C_9360959 c_9360959 = (C_1141128.C_9360959)object;
            return Objects.equals(this.f_8948456, c_9360959.f_8948456);
        }

        @Override
        public int hashCode() {
            return this.f_8948456.hashCode();
        }
    }

    enum C_9927061 implements C_1141128.C_0209752 {
        f_3328014;

        @Override
        public <A> Optional<? extends C_7869828<?>> m_8877899(
            C_9475358<A> c_9475358,
            C_9475358<?> c_94753582,
            C_7869828<? extends C_0991312<Object, ?, ?>> c_7869828,
            C_7869828<? extends C_0991312<Object, ?, ?>> c_78698282
        ) {
            if (c_7869828 instanceof C_6381892 && c_78698282 instanceof C_6381892) {
                C_6381892<?, ?> c_6381892 = (C_6381892<?, ?>)c_7869828;
                C_6381892<?, ?> c_63818922 = (C_6381892<?, ?>)c_78698282;
                C_7869828 c_78698283 = c_6381892.f_9216886;
                C_7869828 c_78698284 = c_63818922.f_9216886;
                if (c_78698283 instanceof C_1112474 && c_78698284 instanceof C_1112474) {
                    C_1112474<?, ?, ?, ?, ?, ?> c_1112474 = (C_1112474<?, ?, ?, ?, ?, ?>)c_78698283;
                    C_1112474<?, ?, ?, ?, ?, ?> c_11124742 = (C_1112474<?, ?, ?, ?, ?, ?>)c_78698284;
                    if (Objects.equals(c_1112474.f_7127851, c_11124742.f_7127851)) {
                        C_1052491<?, ?> c_1052491 = (C_1052491<?, ?>)c_6381892.f_9846794;
                        C_1052491<?, ?> c_10524912 = (C_1052491<?, ?>)c_63818922.f_9846794;
                        return this.m_3650672(c_1112474, c_11124742, c_6381892.f_4171541, c_63818922.f_4171541, c_1052491, c_10524912);
                    }
                }
            }

            return Optional.empty();
        }

        private <R, P, Proof, A, B, C, S, T, U> Optional<? extends C_7869828<R>> m_3650672(
            C_1112474<P, Proof, S, T, A, B> c_1112474,
            C_1112474<?, ?, ?, U, ?, C> c_11124742,
            C_7869828<?> c_7869828,
            C_7869828<?> c_78698282,
            C_1052491<?, ?> c_1052491,
            C_1052491<?, ?> c_10524912
        ) {
            return this.m_9388770(
                c_1112474,
                (C_1112474<P, Proof, T, U, B, C>)c_11124742,
                (C_7869828<C_0991312<Object, B, C>>)c_7869828,
                (C_7869828<C_0991312<Object, A, B>>)c_78698282,
                (C_1052491<B, C>)c_1052491,
                (C_1052491<A, B>)c_10524912
            );
        }

        private <R, P, Proof, A, B, C, S, T, U> Optional<? extends C_7869828<R>> m_9388770(
            C_1112474<P, Proof, S, T, A, B> c_1112474,
            C_1112474<P, Proof, T, U, B, C> c_11124742,
            C_7869828<C_0991312<Object, B, C>> c_7869828,
            C_7869828<C_0991312<Object, A, B>> c_78698282,
            C_1052491<B, C> c_1052491,
            C_1052491<A, B> c_10524912
        ) {
            C_7869828 c_78698283 = c_1112474;
            C_7869828 c_78698284 = C_9972680.m_1561507(c_1052491.m_3474347(), c_7869828, c_78698282);
            return Optional.of(C_9972680.m_6810802(c_78698283, c_78698284, C_3580359.m_5968275(c_10524912.m_3474347(), c_1052491.m_0268561())));
        }
    }
}

