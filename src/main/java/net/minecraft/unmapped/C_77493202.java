package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableSet.Builder;
import com.google.common.reflect.TypeToken;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.util.datafix.optics.Inj1;
import net.minecraft.util.datafix.optics.Inj2;
import net.minecraft.util.datafix.optics.InjTagged;
import net.minecraft.util.datafix.optics.ListTraversal;
import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.Proj1;
import net.minecraft.util.datafix.optics.Proj2;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public final class C_77493202<S, T, A, B> {
    protected final Set<TypeToken<? extends Object>> f_31946850;
    protected final C_50967849<S> f_63891665;
    protected final C_50967849<T> f_88004416;
    protected final C_50967849<A> f_15133780;
    protected final C_50967849<B> f_61205375;
    private final Optic<?, S, T, A, B> f_26907284;

    public C_77493202(
        TypeToken<? extends Object> typeToken,
        C_50967849<S> c_50967849,
        C_50967849<T> c_509678492,
        C_50967849<A> c_509678493,
        C_50967849<B> c_509678494,
        Optic<?, S, T, A, B> optic
    ) {
        this(ImmutableSet.of(typeToken), c_50967849, c_509678492, c_509678493, c_509678494, optic);
    }

    public C_77493202(
        Set<TypeToken<? extends Object>> set,
        C_50967849<S> c_50967849,
        C_50967849<T> c_509678492,
        C_50967849<A> c_509678493,
        C_50967849<B> c_509678494,
        Optic<?, S, T, A, B> optic
    ) {
        this.f_31946850 = set;
        this.f_63891665 = c_50967849;
        this.f_88004416 = c_509678492;
        this.f_15133780 = c_509678493;
        this.f_61205375 = c_509678494;
        this.f_26907284 = optic;
    }

    public <P, Proof2> C_33132821<P, S, T> m_94272939(TypeToken<Proof2> typeToken, C_79245188<Proof2, P> c_79245188, C_33132821<P, A, B> c_33132821) {
        return this.m_16874573(typeToken).orElseThrow(() -> new IllegalArgumentException("Couldn't upcast")).m_00377701(c_79245188).apply(c_33132821);
    }

    public Optic<?, S, T, A, B> m_36577497() {
        return this.f_26907284;
    }

    public Set<TypeToken<? extends Object>> m_68525226() {
        return this.f_31946850;
    }

    public C_50967849<S> m_56697986() {
        return this.f_63891665;
    }

    public C_50967849<T> m_21889140() {
        return this.f_88004416;
    }

    public C_50967849<A> m_15019532() {
        return this.f_15133780;
    }

    public C_50967849<B> m_51780637() {
        return this.f_61205375;
    }

    public <A1, B1> C_77493202<S, T, A1, B1> m_24769189(C_77493202<A, B, A1, B1> c_77493202) {
        Builder builder = ImmutableSet.builder();
        builder.addAll(this.f_31946850);
        builder.addAll(c_77493202.f_31946850);
        return new C_77493202<>(
            builder.build(),
            this.f_63891665,
            this.f_88004416,
            c_77493202.f_15133780,
            c_77493202.f_61205375,
            this.m_36577497().m_22645825(c_77493202.m_36577497())
        );
    }

    public <Proof2> Optional<Optic<? super Proof2, S, T, A, B>> m_16874573(TypeToken<Proof2> typeToken) {
        return m_64798016(this.f_31946850, typeToken) ? Optional.of((Optic<? super Proof2, S, T, A, B>)this.f_26907284) : Optional.empty();
    }

    public static <Proof2> boolean m_64798016(Collection<TypeToken<? extends Object>> collection, TypeToken<Proof2> typeToken) {
        return collection.stream().allMatch(typeToken2 -> typeToken2.isSupertypeOf(typeToken));
    }

    public static <S, T> C_77493202<S, T, S, T> m_18749896(C_50967849<S> c_50967849, C_50967849<T> c_509678492) {
        return new C_77493202<>(Profunctor.Mu.f_93862416, c_50967849, c_509678492, c_50967849, c_509678492, Optics.m_22073860());
    }

    public static <F, G, F2> C_77493202<C_16692459<F, G>, C_16692459<F2, G>, F, F2> m_29676535(
        C_50967849<F> c_50967849, C_50967849<G> c_509678492, C_50967849<F2> c_509678493
    ) {
        return new C_77493202<>(
            Cartesian.Mu.f_03517617,
            C_17592268.m_81643940(c_50967849, c_509678492),
            C_17592268.m_81643940(c_509678493, c_509678492),
            c_50967849,
            c_509678493,
            new Proj1<>()
        );
    }

    public static <F, G, G2> C_77493202<C_16692459<F, G>, C_16692459<F, G2>, G, G2> m_98041097(
        C_50967849<F> c_50967849, C_50967849<G> c_509678492, C_50967849<G2> c_509678493
    ) {
        return new C_77493202<>(
            Cartesian.Mu.f_03517617,
            C_17592268.m_81643940(c_50967849, c_509678492),
            C_17592268.m_81643940(c_50967849, c_509678493),
            c_509678492,
            c_509678493,
            new Proj2<>()
        );
    }

    public static <F, G, F2> C_77493202<C_24124181<F, G>, C_24124181<F2, G>, F, F2> m_20452654(
        C_50967849<F> c_50967849, C_50967849<G> c_509678492, C_50967849<F2> c_509678493
    ) {
        return new C_77493202<>(
            Cocartesian.Mu.f_31688131,
            C_17592268.m_06571352(c_50967849, c_509678492),
            C_17592268.m_06571352(c_509678493, c_509678492),
            c_50967849,
            c_509678493,
            new Inj1<>()
        );
    }

    public static <F, G, G2> C_77493202<C_24124181<F, G>, C_24124181<F, G2>, G, G2> m_41668684(
        C_50967849<F> c_50967849, C_50967849<G> c_509678492, C_50967849<G2> c_509678493
    ) {
        return new C_77493202<>(
            Cocartesian.Mu.f_31688131,
            C_17592268.m_06571352(c_50967849, c_509678492),
            C_17592268.m_06571352(c_50967849, c_509678493),
            c_509678492,
            c_509678493,
            new Inj2<>()
        );
    }

    public static <K, V, K2> C_77493202<List<C_16692459<K, V>>, List<C_16692459<K2, V>>, K, K2> m_02744166(
        C_50967849<K> c_50967849, C_50967849<K2> c_509678492, C_50967849<V> c_509678493
    ) {
        return new C_77493202<>(
            TraversalP.Mu.f_62211163,
            C_17592268.m_48117320(c_50967849, c_509678493),
            C_17592268.m_48117320(c_509678492, c_509678493),
            c_50967849,
            c_509678492,
            new ListTraversal<C_16692459<F, G>, C_16692459<F2, G>>().m_58568926(Optics.m_41329149())
        );
    }

    public static <K, V, V2> C_77493202<List<C_16692459<K, V>>, List<C_16692459<K, V2>>, V, V2> m_90092634(
        C_50967849<K> c_50967849, C_50967849<V> c_509678492, C_50967849<V2> c_509678493
    ) {
        return new C_77493202<>(
            TraversalP.Mu.f_62211163,
            C_17592268.m_48117320(c_50967849, c_509678492),
            C_17592268.m_48117320(c_50967849, c_509678493),
            c_509678492,
            c_509678493,
            new ListTraversal<C_16692459<F, G>, C_16692459<F, G2>>().m_58568926(Optics.m_86062014())
        );
    }

    public static <A, B> C_77493202<List<A>, List<B>, A, B> m_34609176(C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return new C_77493202<>(
            TraversalP.Mu.f_62211163, C_17592268.m_88160853(c_50967849), C_17592268.m_88160853(c_509678492), c_50967849, c_509678492, new ListTraversal<>()
        );
    }

    public static <K, A, B> C_77493202<C_16692459<K, ?>, C_16692459<K, ?>, A, B> m_01444903(
        C_57879492.C_86853855<K> c_86853855, K object, C_50967849<A> c_50967849, C_50967849<B> c_509678492
    ) {
        if (!Objects.equals(c_86853855.m_49908730().get(object), c_50967849)) {
            throw new IllegalArgumentException("Focused type doesn't match.");
        }

        Map<K, C_50967849<?>> map = Maps.newHashMap(c_86853855.m_49908730());
        map.put(object, c_509678492);
        C_50967849<C_16692459<K, ?>> c_509678493 = C_17592268.m_74053374(c_86853855.m_29573634(), c_86853855.m_13373213(), map);
        return new C_77493202<>(Cocartesian.Mu.f_31688131, c_86853855, c_509678493, c_50967849, c_509678492, new InjTagged<>(object));
    }
}

