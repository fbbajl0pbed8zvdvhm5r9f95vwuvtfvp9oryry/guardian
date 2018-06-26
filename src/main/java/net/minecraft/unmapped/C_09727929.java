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

public interface C_09727929 {
    <A> Optional<? extends C_40598989<A>> m_37700665(C_50967849<A> c_50967849, C_40598989<A> c_40598989);

    default <A, B> Optional<C_78771397<A, B>> m_62062588(C_78771397<A, B> c_78771397) {
        return this.m_37700665(c_78771397.m_81023014(), c_78771397.m_03897081())
            .map(c_40598989 -> C_78771397.m_46506640(c_78771397.m_18281443(), c_78771397.m_55360476(), (C_40598989<C_33132821<Object, A, B>>)c_40598989));
    }

    default <A, B> C_78771397<A, B> m_27767723(C_78771397<A, B> c_78771397) {
        return Utils.m_35906685(this.m_62062588(c_78771397), c_78771397);
    }

    static C_09727929 m_10737447(List<Supplier<C_09727929>> list) {
        return new C_09727929.C_42946362(list);
    }

    static C_09727929 m_57312181(C_09727929 c_09727929, C_09727929 c_097279292) {
        return new C_09727929.C_72908340(c_09727929, () -> c_097279292);
    }

    static C_09727929 m_92079131(C_09727929 c_09727929, Supplier<C_09727929> supplier) {
        return new C_09727929.C_72908340(c_09727929, supplier);
    }

    static C_09727929 m_49666554(C_09727929 c_09727929) {
        return new C_09727929.C_06186634(c_09727929);
    }

    static C_09727929 m_60420642(C_09727929 c_09727929) {
        return m_92079131(c_09727929, () -> m_49666554(m_60420642(c_09727929)));
    }

    static C_09727929 m_46376026(C_09727929 c_09727929) {
        return new C_09727929.C_82443403(c_09727929);
    }

    final class C_06186634 implements C_09727929 {
        private final C_09727929 f_02713403;

        public C_06186634(C_09727929 c_09727929) {
            this.f_02713403 = c_09727929;
        }

        @Override
        public <A> Optional<? extends C_40598989<A>> m_37700665(C_50967849<A> c_50967849, C_40598989<A> c_40598989) {
            return c_40598989.m_79763336(this.f_02713403, c_50967849);
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_09727929.C_06186634)) {
                return false;
            }

            C_09727929.C_06186634 c_06186634 = (C_09727929.C_06186634)object;
            return Objects.equals(this.f_02713403, c_06186634.f_02713403);
        }

        @Override
        public int hashCode() {
            return this.f_02713403.hashCode();
        }
    }

    enum C_08565901 implements C_09727929 {
        INSTANCE;

        @Override
        public <A> Optional<? extends C_40598989<A>> m_37700665(C_50967849<A> c_50967849, C_40598989<A> c_40598989) {
            if (c_40598989 instanceof C_58746328) {
                C_58746328<?, ?> c_58746328 = (C_58746328<?, ?>)c_40598989;
                if (c_58746328.f_74900020 instanceof C_58746328) {
                    C_58746328<?, ?> c_587463282 = (C_58746328<?, ?>)c_58746328.f_74900020;
                    return this.m_23847460(c_58746328, c_587463282);
                }
            }

            return Optional.empty();
        }

        private <A, B, C, D, E> Optional<? extends C_40598989<A>> m_23847460(C_58746328<D, E> c_58746328, C_58746328<B, C> c_587463282) {
            C_40598989<?> c_40598989 = c_587463282.f_85219135;
            return Optional.of(
                C_14737447.m_11802624(
                    C_14737447.m_04673352(
                        c_58746328.f_89096698, (C_40598989<C_33132821<Object, D, A>>)c_58746328.f_85219135, (C_40598989<C_33132821<Object, A, D>>)c_40598989
                    ),
                    (C_40598989<A>)c_587463282.f_74900020,
                    (C_50967849<A>)c_587463282.f_89096698
                )
            );
        }
    }

    interface C_08884112 extends C_09727929 {
        @Override
        default <A> Optional<? extends C_40598989<A>> m_37700665(C_50967849<A> c_50967849, C_40598989<A> c_40598989) {
            if (c_40598989 instanceof C_96297085) {
                C_96297085<?, ?, ?> c_96297085 = (C_96297085<?, ?, ?>)c_40598989;
                C_40598989 c_405989892 = c_96297085.f_82470792;
                C_40598989 c_405989893 = c_96297085.f_01653912;
                if (c_405989892 instanceof C_96297085) {
                    C_96297085<?, ?, ?> c_962970852 = (C_96297085<?, ?, ?>)c_405989892;
                    return this.m_63949902(c_50967849, c_96297085.f_19976541, c_962970852.f_01653912, c_96297085.f_01653912).map(c_40598989x -> {
                        if (c_40598989x instanceof C_96297085) {
                            C_96297085<?, ?, ?> c_962970852x = (C_96297085<?, ?, ?>)c_40598989x;
                            return m_10750299(c_962970852x, c_962970852);
                        } else {
                            return m_90535251(c_962970852, c_40598989x);
                        }
                    });
                } else if (c_405989893 instanceof C_96297085) {
                    C_96297085<?, ?, ?> c_962970853 = (C_96297085<?, ?, ?>)c_405989893;
                    return this.m_63949902(c_50967849, c_96297085.f_19976541, c_96297085.f_82470792, c_962970853.f_82470792).map(c_40598989x -> {
                        if (c_40598989x instanceof C_96297085) {
                            C_96297085<?, ?, ?> c_962970852 = (C_96297085<?, ?, ?>)c_40598989x;
                            return m_01955154(c_962970853, c_962970852);
                        } else {
                            return m_85190146(c_40598989x, c_962970853);
                        }
                    });
                } else {
                    return (Optional<? extends C_40598989<A>>)this.m_63949902(c_50967849, c_96297085.f_19976541, c_96297085.f_82470792, c_96297085.f_01653912);
                }
            } else {
                return Optional.empty();
            }
        }

        static <A, B, C, D> C_40598989<D> m_85190146(C_40598989<?> c_40598989, C_96297085<A, B, C> c_96297085) {
            return new C_96297085<>(c_96297085.f_19976541, (C_40598989<C_33132821<Object, B, C>>)c_40598989, c_96297085.f_01653912);
        }

        static <A, B, C, D> C_40598989<D> m_90535251(C_96297085<A, B, C> c_96297085, C_40598989<?> c_40598989) {
            return new C_96297085<>(c_96297085.f_19976541, c_96297085.f_82470792, (C_40598989<C_33132821<Object, A, B>>)c_40598989);
        }

        static <A, B, C, D, E> C_40598989<E> m_10750299(C_96297085<A, B, C> c_96297085, C_96297085<?, ?, D> c_962970852) {
            C_96297085<A, C, D> c_962970853 = (C_96297085<A, C, D>)c_962970852;
            return new C_96297085<>(
                c_96297085.f_19976541, new C_96297085<>(c_962970853.f_19976541, c_962970853.f_82470792, c_96297085.f_82470792), c_96297085.f_01653912
            );
        }

        static <A, B, C, D, E> C_40598989<E> m_01955154(C_96297085<A, B, D> c_96297085, C_96297085<?, C, ?> c_962970852) {
            C_96297085<B, C, D> c_962970853 = (C_96297085<B, C, D>)c_962970852;
            return new C_96297085<>(
                c_962970853.f_19976541,
                c_962970853.f_82470792,
                new C_96297085<>(
                    (C_50967849<C>)c_96297085.f_19976541,
                    (C_40598989<C_33132821<Object, C, C>>)c_962970853.f_01653912,
                    (C_40598989<C_33132821<Object, A, C>>)c_96297085.f_01653912
                )
            );
        }

        <A> Optional<? extends C_40598989<?>> m_63949902(
            C_50967849<A> c_50967849,
            C_50967849<?> c_509678492,
            C_40598989<? extends C_33132821<Object, ?, ?>> c_40598989,
            C_40598989<? extends C_33132821<Object, ?, ?>> c_405989892
        );
    }

    enum C_23280831 implements C_09727929.C_08884112 {
        INSTANCE;

        @Override
        public <A> Optional<? extends C_40598989<?>> m_63949902(
            C_50967849<A> c_50967849,
            C_50967849<?> c_509678492,
            C_40598989<? extends C_33132821<Object, ?, ?>> c_40598989,
            C_40598989<? extends C_33132821<Object, ?, ?>> c_405989892
        ) {
            if (c_40598989 instanceof C_28483790 && c_405989892 instanceof C_28483790) {
                C_28483790<?, ?> c_28483790 = (C_28483790<?, ?>)c_40598989;
                C_28483790<?, ?> c_284837902 = (C_28483790<?, ?>)c_405989892;
                C_07618270 c_07618270 = c_28483790.f_36229688.m_29931214();
                if (Objects.equals(c_07618270, c_284837902.f_36229688.m_29931214()) && c_28483790.f_05404287 == c_284837902.f_05404287) {
                    List<C_14068168<?, ?>> list = Lists.newArrayList();
                    BitSet bitSet = new BitSet(c_07618270.m_90670445());
                    BitSet bitSet2 = new BitSet(c_07618270.m_90670445());

                    for (int i = 0; i < c_07618270.m_90670445(); i++) {
                        C_14068168<?, ?> c_14068168 = c_28483790.f_14193951.m_30272143(i);
                        C_14068168<?, ?> c_140681682 = c_284837902.f_14193951.m_30272143(i);
                        boolean bl = Objects.equals(C_09727929.C_38013817.INSTANCE.m_27767723(c_14068168.m_17381176()).m_03897081(), C_14737447.m_39427980());
                        boolean bl2 = Objects.equals(c_140681682.m_17381176().m_03897081(), C_14737447.m_39427980());
                        bitSet.set(i, !bl);
                        bitSet2.set(i, !bl2);
                    }

                    BitSet bitSet3 = ObjectUtils.clone(bitSet);
                    bitSet3.or(bitSet2);

                    for (int j = 0; j < c_07618270.m_90670445(); j++) {
                        C_14068168<?, ?> c_140681683 = c_28483790.f_14193951.m_30272143(j);
                        C_14068168<?, ?> c_140681684 = c_284837902.f_14193951.m_30272143(j);
                        C_40598989<?> c_405989893 = C_09727929.C_38013817.INSTANCE.m_27767723(c_140681683.m_17381176()).m_03897081();
                        boolean bl3 = Objects.equals(c_405989893, C_14737447.m_39427980());
                        if (c_140681683.m_24310443().intersects(bitSet2) || c_140681684.m_24310443().intersects(bitSet)) {
                            return Optional.empty();
                        }

                        C_40598989 c_405989894;
                        if (bl3) {
                            c_405989894 = C_14737447.m_39427980();
                        } else {
                            if (!(c_405989893 instanceof C_96297085)) {
                                return Optional.empty();
                            }

                            C_96297085<?, ?, ?> c_96297085 = (C_96297085<?, ?, ?>)c_405989893;
                            if (!Objects.equals(c_96297085.f_01653912, C_14737447.m_70395040(c_07618270.m_80659540(j)))) {
                                return Optional.empty();
                            }

                            c_405989894 = c_96297085.f_82470792;
                        }

                        list.add(this.m_62823231(c_405989894, c_140681683.m_17381176().m_55360476(), bitSet3, c_140681684.m_17381176()));
                    }

                    C_84002844 c_84002844 = new C_69416716("Fused[" + c_28483790.f_14193951 + ", " + c_284837902.f_14193951 + "]", list);
                    return Optional.of(c_07618270.m_36021480(c_84002844).apply(c_28483790.f_05404287).m_17381176().m_03897081());
                }
            }

            return Optional.empty();
        }

        private <A, B, C> C_14068168<A, C> m_62823231(C_40598989<?> c_40598989, C_50967849<C> c_50967849, BitSet bitSet, C_78771397<A, B> c_78771397) {
            C_40598989 c_405989892 = C_14737447.m_04673352(c_78771397.m_55360476(), (C_40598989<C_33132821<Object, B, C>>)c_40598989, c_78771397.m_03897081());
            return new C_14068168<>(C_78771397.m_46506640(c_78771397.m_18281443(), c_50967849, c_405989892), bitSet);
        }
    }

    enum C_26374926 implements C_09727929 {
        INSTANCE;

        @Override
        public <A> Optional<? extends C_40598989<A>> m_37700665(C_50967849<A> c_50967849, C_40598989<A> c_40598989) {
            if (c_40598989 instanceof C_96297085) {
                C_96297085<?, ?, ?> c_96297085 = (C_96297085<?, ?, ?>)c_40598989;
                C_40598989 c_405989892 = c_96297085.f_82470792;
                C_40598989 c_405989893 = c_96297085.f_01653912;
                if (c_405989892 instanceof C_86525213 && c_405989893 instanceof C_86525213) {
                    C_86525213<?, ?, ?, ?, ?, ?> c_86525213 = (C_86525213<?, ?, ?, ?, ?, ?>)c_405989892;
                    C_86525213<?, ?, ?, ?, ?, ?> c_865252132 = (C_86525213<?, ?, ?, ?, ?, ?>)c_405989893;
                    if (Objects.equals(c_86525213.f_39284734, c_865252132.f_39284734)) {
                        return Optional.of(this.m_61445289(c_86525213, c_865252132));
                    }
                }
            }

            return Optional.empty();
        }

        private <R, P, Proof, X, Y, S, T, A, B> R m_61445289(C_86525213<?, ?, X, Y, ?, ?> c_86525213, C_86525213<P, Proof, S, T, A, B> c_865252132) {
            C_86525213<P, Proof, X, Y, S, T> c_865252133 = (C_86525213<P, Proof, X, Y, S, T>)c_86525213;
            return (R)C_14737447.<P, Proof, X, Y, A, B>m_75682841(c_865252133.f_58021877.m_58568926(c_865252132.f_58021877), c_865252132.f_39284734);
        }
    }

    enum C_38013817 implements C_09727929 {
        INSTANCE;

        @Override
        public <A> Optional<? extends C_40598989<A>> m_37700665(C_50967849<A> c_50967849, C_40598989<A> c_40598989) {
            if (c_40598989 instanceof C_96297085) {
                C_96297085<?, ?, ?> c_96297085 = (C_96297085<?, ?, ?>)c_40598989;
                C_40598989 c_405989892 = c_96297085.f_82470792;
                if (c_405989892 instanceof C_96297085) {
                    C_96297085<?, ?, ?> c_962970852 = (C_96297085<?, ?, ?>)c_405989892;
                    return m_77046977(c_96297085, c_962970852);
                }
            }

            return Optional.empty();
        }

        private static <A, B, C, D, E> Optional<C_40598989<E>> m_77046977(C_96297085<A, B, D> c_96297085, C_96297085<?, C, ?> c_962970852) {
            C_96297085<B, C, D> c_962970853 = (C_96297085<B, C, D>)c_962970852;
            return Optional.of(
                new C_96297085<>(
                    c_962970853.f_19976541,
                    c_962970853.f_82470792,
                    new C_96297085<>(
                        (C_50967849<C>)c_96297085.f_19976541,
                        (C_40598989<C_33132821<Object, C, C>>)c_962970853.f_01653912,
                        (C_40598989<C_33132821<Object, A, C>>)c_96297085.f_01653912
                    )
                )
            );
        }
    }

    enum C_38906629 implements C_09727929 {
        INSTANCE;

        @Override
        public <A> Optional<? extends C_40598989<A>> m_37700665(C_50967849<A> c_50967849, C_40598989<A> c_40598989) {
            if (c_40598989 instanceof C_96297085) {
                C_96297085<?, ?, ?> c_96297085 = (C_96297085<?, ?, ?>)c_40598989;
                C_40598989 c_405989892 = c_96297085.f_01653912;
                if (c_405989892 instanceof C_96297085) {
                    C_96297085<?, ?, ?> c_962970852 = (C_96297085<?, ?, ?>)c_405989892;
                    return m_34632933(c_962970852, c_96297085);
                }
            }

            return Optional.empty();
        }

        private static <A, B, C, D, E> Optional<C_40598989<E>> m_34632933(C_96297085<A, B, C> c_96297085, C_96297085<?, ?, D> c_962970852) {
            C_96297085<A, C, D> c_962970853 = (C_96297085<A, C, D>)c_962970852;
            return Optional.of(
                new C_96297085<>(
                    c_96297085.f_19976541, new C_96297085<>(c_962970853.f_19976541, c_962970853.f_82470792, c_96297085.f_82470792), c_96297085.f_01653912
                )
            );
        }
    }

    final class C_42946362 implements C_09727929 {
        private final List<Supplier<C_09727929>> f_09080661;

        public C_42946362(List<Supplier<C_09727929>> list) {
            this.f_09080661 = ImmutableList.copyOf(list);
        }

        @Override
        public <A> Optional<? extends C_40598989<A>> m_37700665(C_50967849<A> c_50967849, C_40598989<A> c_40598989) {
            Optional<? extends C_40598989<A>> optional = Optional.of(c_40598989);

            for (Supplier<C_09727929> supplier : this.f_09080661) {
                optional = optional.flatMap(c_40598989x -> supplier.get().m_37700665(c_50967849, c_40598989x));
            }

            return optional;
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_09727929.C_42946362)) {
                return false;
            }

            C_09727929.C_42946362 c_42946362 = (C_09727929.C_42946362)object;
            return Objects.equals(this.f_09080661, c_42946362.f_09080661);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_09080661);
        }
    }

    enum C_62351632 implements C_09727929.C_08884112 {
        INSTANCE;

        @Override
        public <A> Optional<? extends C_40598989<?>> m_63949902(
            C_50967849<A> c_50967849,
            C_50967849<?> c_509678492,
            C_40598989<? extends C_33132821<Object, ?, ?>> c_40598989,
            C_40598989<? extends C_33132821<Object, ?, ?>> c_405989892
        ) {
            if (c_40598989 instanceof C_58746328 && c_405989892 instanceof C_58746328) {
                C_58746328<?, ?> c_58746328 = (C_58746328<?, ?>)c_40598989;
                C_58746328<?, ?> c_587463282 = (C_58746328<?, ?>)c_405989892;
                C_40598989 c_405989893 = c_58746328.f_85219135;
                C_40598989 c_405989894 = c_587463282.f_85219135;
                if (c_405989893 instanceof C_86525213 && c_405989894 instanceof C_86525213) {
                    C_86525213<?, ?, ?, ?, ?, ?> c_86525213 = (C_86525213<?, ?, ?, ?, ?, ?>)c_405989893;
                    C_86525213<?, ?, ?, ?, ?, ?> c_865252132 = (C_86525213<?, ?, ?, ?, ?, ?>)c_405989894;
                    Optic<?, ?, ?, ?, ?> optic = c_86525213.f_58021877;

                    while (optic instanceof Optic.CompositionOptic) {
                        optic = ((Optic.CompositionOptic)optic).m_59016441();
                    }

                    Optic<?, ?, ?, ?, ?> optic2 = c_865252132.f_58021877;

                    while (optic2 instanceof Optic.CompositionOptic) {
                        optic2 = ((Optic.CompositionOptic)optic2).m_59016441();
                    }

                    if (Objects.equals(optic, Optics.m_98406416()) && Objects.equals(optic2, Optics.m_67855281())) {
                        C_43223198<?, ?> c_43223198 = (C_43223198<?, ?>)c_58746328.f_89096698;
                        C_43223198<?, ?> c_432231982 = (C_43223198<?, ?>)c_587463282.f_89096698;
                        return Optional.of(this.m_37654718(c_43223198, c_432231982, c_58746328, c_587463282));
                    }
                }
            }

            return Optional.empty();
        }

        private <R, A, A2, B, B2> R m_37654718(
            C_43223198<B, B2> c_43223198, C_43223198<A, A2> c_432231982, C_58746328<?, ?> c_58746328, C_58746328<?, ?> c_587463282
        ) {
            return (R)C_14737447.m_04673352(C_17592268.m_06571352(c_432231982.m_63711054(), c_43223198.m_41841070()), c_587463282, c_58746328);
        }
    }

    enum C_64987748 implements C_09727929 {
        INSTANCE;

        @Override
        public <A> Optional<? extends C_40598989<A>> m_37700665(C_50967849<A> c_50967849, C_40598989<A> c_40598989) {
            if (c_40598989 instanceof C_58746328) {
                C_58746328<?, A> c_58746328 = (C_58746328<?, A>)c_40598989;
                C_40598989 c_405989892 = c_58746328.f_85219135;
                if (c_405989892 instanceof C_86525213 && Objects.equals(c_58746328.f_74900020, C_14737447.m_39427980())) {
                    return Optional.of(C_14737447.m_39427980());
                }
            }

            return Optional.empty();
        }
    }

    final class C_72908340 implements C_09727929 {
        protected final C_09727929 f_88166246;
        protected final Supplier<C_09727929> f_82610816;

        public C_72908340(C_09727929 c_09727929, Supplier<C_09727929> supplier) {
            this.f_88166246 = c_09727929;
            this.f_82610816 = supplier;
        }

        @Override
        public <A> Optional<? extends C_40598989<A>> m_37700665(C_50967849<A> c_50967849, C_40598989<A> c_40598989) {
            Optional<? extends C_40598989<A>> optional = this.f_88166246.m_37700665(c_50967849, c_40598989);
            return optional.isPresent() ? optional : this.f_82610816.get().m_37700665(c_50967849, c_40598989);
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_09727929.C_72908340)) {
                return false;
            }

            C_09727929.C_72908340 c_72908340 = (C_09727929.C_72908340)object;
            return Objects.equals(this.f_88166246, c_72908340.f_88166246) && Objects.equals(this.f_82610816, c_72908340.f_82610816);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_88166246, this.f_82610816);
        }
    }

    final class C_82443403 implements C_09727929 {
        private final C_09727929 f_05845966;

        public C_82443403(C_09727929 c_09727929) {
            this.f_05845966 = c_09727929;
        }

        @Override
        public <A> Optional<? extends C_40598989<A>> m_37700665(C_50967849<A> c_50967849, C_40598989<A> c_40598989) {
            Optional<? extends C_40598989<A>> optional = Optional.of(c_40598989);

            while (true) {
                Optional<? extends C_40598989<A>> optional2 = optional.flatMap(
                    c_40598989x -> this.f_05845966.m_37700665(c_50967849, c_40598989x).map(c_40598989xx -> c_40598989xx)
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
                C_09727929.C_82443403 c_82443403 = (C_09727929.C_82443403)object;
                return Objects.equals(this.f_05845966, c_82443403.f_05845966);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_05845966);
        }
    }

    enum C_82928734 implements C_09727929.C_08884112 {
        INSTANCE;

        @Override
        public <A> Optional<? extends C_40598989<?>> m_63949902(
            C_50967849<A> c_50967849,
            C_50967849<?> c_509678492,
            C_40598989<? extends C_33132821<Object, ?, ?>> c_40598989,
            C_40598989<? extends C_33132821<Object, ?, ?>> c_405989892
        ) {
            if (c_40598989 instanceof C_58746328 && c_405989892 instanceof C_58746328) {
                C_58746328<?, ?> c_58746328 = (C_58746328<?, ?>)c_40598989;
                C_58746328<?, ?> c_587463282 = (C_58746328<?, ?>)c_405989892;
                C_40598989 c_405989893 = c_58746328.f_85219135;
                C_40598989 c_405989894 = c_587463282.f_85219135;
                if (c_405989893 instanceof C_86525213 && c_405989894 instanceof C_86525213) {
                    C_86525213<?, ?, ?, ?, ?, ?> c_86525213 = (C_86525213<?, ?, ?, ?, ?, ?>)c_405989893;
                    C_86525213<?, ?, ?, ?, ?, ?> c_865252132 = (C_86525213<?, ?, ?, ?, ?, ?>)c_405989894;
                    Optic<?, ?, ?, ?, ?> optic = c_86525213.f_58021877;

                    while (optic instanceof Optic.CompositionOptic) {
                        optic = ((Optic.CompositionOptic)optic).m_59016441();
                    }

                    Optic<?, ?, ?, ?, ?> optic2 = c_865252132.f_58021877;

                    while (optic2 instanceof Optic.CompositionOptic) {
                        optic2 = ((Optic.CompositionOptic)optic2).m_59016441();
                    }

                    if (Objects.equals(optic, Optics.m_86062014()) && Objects.equals(optic2, Optics.m_41329149())) {
                        C_43223198<?, ?> c_43223198 = (C_43223198<?, ?>)c_58746328.f_89096698;
                        C_43223198<?, ?> c_432231982 = (C_43223198<?, ?>)c_587463282.f_89096698;
                        return Optional.of(this.m_93419767(c_43223198, c_432231982, c_58746328, c_587463282));
                    }
                }
            }

            return Optional.empty();
        }

        private <R, A, A2, B, B2> R m_93419767(
            C_43223198<B, B2> c_43223198, C_43223198<A, A2> c_432231982, C_58746328<?, ?> c_58746328, C_58746328<?, ?> c_587463282
        ) {
            return (R)C_14737447.m_04673352(C_17592268.m_81643940(c_432231982.m_63711054(), c_43223198.m_41841070()), c_587463282, c_58746328);
        }
    }

    enum C_88105718 implements C_09727929.C_08884112 {
        INSTANCE;

        @Override
        public <A> Optional<? extends C_40598989<?>> m_63949902(
            C_50967849<A> c_50967849,
            C_50967849<?> c_509678492,
            C_40598989<? extends C_33132821<Object, ?, ?>> c_40598989,
            C_40598989<? extends C_33132821<Object, ?, ?>> c_405989892
        ) {
            if (c_40598989 instanceof C_58746328 && c_405989892 instanceof C_58746328) {
                C_58746328<?, ?> c_58746328 = (C_58746328<?, ?>)c_40598989;
                C_58746328<?, ?> c_587463282 = (C_58746328<?, ?>)c_405989892;
                C_40598989 c_405989893 = c_58746328.f_85219135;
                C_40598989 c_405989894 = c_587463282.f_85219135;
                if (c_405989893 instanceof C_86525213 && c_405989894 instanceof C_86525213) {
                    C_86525213<?, ?, ?, ?, ?, ?> c_86525213 = (C_86525213<?, ?, ?, ?, ?, ?>)c_405989893;
                    C_86525213<?, ?, ?, ?, ?, ?> c_865252132 = (C_86525213<?, ?, ?, ?, ?, ?>)c_405989894;
                    if (Objects.equals(c_86525213.f_58021877, c_865252132.f_58021877)) {
                        C_43223198<?, ?> c_43223198 = (C_43223198<?, ?>)c_58746328.f_89096698;
                        C_43223198<?, ?> c_432231982 = (C_43223198<?, ?>)c_587463282.f_89096698;
                        return this.m_69673490(c_86525213, c_865252132, c_58746328.f_74900020, c_587463282.f_74900020, c_43223198, c_432231982);
                    }
                }
            }

            return Optional.empty();
        }

        private <R, P, Proof, A, B, C, S, T, U> Optional<? extends C_40598989<R>> m_69673490(
            C_86525213<P, Proof, S, T, A, B> c_86525213,
            C_86525213<?, ?, ?, U, ?, C> c_865252132,
            C_40598989<?> c_40598989,
            C_40598989<?> c_405989892,
            C_43223198<?, ?> c_43223198,
            C_43223198<?, ?> c_432231982
        ) {
            return this.m_72166579(
                c_86525213,
                (C_86525213<P, Proof, T, U, B, C>)c_865252132,
                (C_40598989<C_33132821<Object, B, C>>)c_40598989,
                (C_40598989<C_33132821<Object, A, B>>)c_405989892,
                (C_43223198<B, C>)c_43223198,
                (C_43223198<A, B>)c_432231982
            );
        }

        private <R, P, Proof, A, B, C, S, T, U> Optional<? extends C_40598989<R>> m_72166579(
            C_86525213<P, Proof, S, T, A, B> c_86525213,
            C_86525213<P, Proof, T, U, B, C> c_865252132,
            C_40598989<C_33132821<Object, B, C>> c_40598989,
            C_40598989<C_33132821<Object, A, B>> c_405989892,
            C_43223198<B, C> c_43223198,
            C_43223198<A, B> c_432231982
        ) {
            C_40598989 c_405989893 = c_86525213;
            C_40598989 c_405989894 = C_14737447.m_04673352(c_43223198.m_63711054(), c_40598989, c_405989892);
            return Optional.of(C_14737447.m_11802624(c_405989893, c_405989894, C_17592268.m_37738905(c_432231982.m_63711054(), c_43223198.m_41841070())));
        }
    }
}

