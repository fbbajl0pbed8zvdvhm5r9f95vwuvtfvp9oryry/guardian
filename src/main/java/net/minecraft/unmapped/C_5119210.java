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

public final class C_5119210<S, T, A, B> {
    protected final Set<TypeToken<? extends Object>> f_0604986;
    protected final C_9475358<S> f_5582379;
    protected final C_9475358<T> f_1087242;
    protected final C_9475358<A> f_2521739;
    protected final C_9475358<B> f_1224741;
    private final Optic<?, S, T, A, B> f_8244702;

    public C_5119210(
        TypeToken<? extends Object> typeToken,
        C_9475358<S> c_9475358,
        C_9475358<T> c_94753582,
        C_9475358<A> c_94753583,
        C_9475358<B> c_94753584,
        Optic<?, S, T, A, B> optic
    ) {
        this(ImmutableSet.of(typeToken), c_9475358, c_94753582, c_94753583, c_94753584, optic);
    }

    public C_5119210(
        Set<TypeToken<? extends Object>> set,
        C_9475358<S> c_9475358,
        C_9475358<T> c_94753582,
        C_9475358<A> c_94753583,
        C_9475358<B> c_94753584,
        Optic<?, S, T, A, B> optic
    ) {
        this.f_0604986 = set;
        this.f_5582379 = c_9475358;
        this.f_1087242 = c_94753582;
        this.f_2521739 = c_94753583;
        this.f_1224741 = c_94753584;
        this.f_8244702 = optic;
    }

    public <P, Proof2> C_0991312<P, S, T> m_2245045(TypeToken<Proof2> typeToken, C_5938125<Proof2, P> c_5938125, C_0991312<P, A, B> c_0991312) {
        return this.m_3990808(typeToken).orElseThrow(() -> new IllegalArgumentException("Couldn't upcast")).eval(c_5938125).apply(c_0991312);
    }

    public Optic<?, S, T, A, B> m_6143692() {
        return this.f_8244702;
    }

    public Set<TypeToken<? extends Object>> m_1043375() {
        return this.f_0604986;
    }

    public C_9475358<S> m_7823528() {
        return this.f_5582379;
    }

    public C_9475358<T> m_4240683() {
        return this.f_1087242;
    }

    public C_9475358<A> m_2183758() {
        return this.f_2521739;
    }

    public C_9475358<B> m_1702592() {
        return this.f_1224741;
    }

    public <A1, B1> C_5119210<S, T, A1, B1> m_9597593(C_5119210<A, B, A1, B1> c_5119210) {
        Builder builder = ImmutableSet.builder();
        builder.addAll(this.f_0604986);
        builder.addAll(c_5119210.f_0604986);
        return new C_5119210<>(
            builder.build(), this.f_5582379, this.f_1087242, c_5119210.f_2521739, c_5119210.f_1224741, this.m_6143692().m_1898193(c_5119210.m_6143692())
        );
    }

    public <Proof2> Optional<Optic<? super Proof2, S, T, A, B>> m_3990808(TypeToken<Proof2> typeToken) {
        return m_1612411(this.f_0604986, typeToken) ? Optional.of((Optic<? super Proof2, S, T, A, B>)this.f_8244702) : Optional.empty();
    }

    public static <Proof2> boolean m_1612411(Collection<TypeToken<? extends Object>> collection, TypeToken<Proof2> typeToken) {
        return collection.stream().allMatch(typeToken2 -> typeToken2.isSupertypeOf(typeToken));
    }

    public static <S, T> C_5119210<S, T, S, T> m_6147061(C_9475358<S> c_9475358, C_9475358<T> c_94753582) {
        return new C_5119210<>(Profunctor.Mu.f_3218631, c_9475358, c_94753582, c_9475358, c_94753582, Optics.m_5077650());
    }

    public static <F, G, F2> C_5119210<C_3327223<F, G>, C_3327223<F2, G>, F, F2> m_3536050(
        C_9475358<F> c_9475358, C_9475358<G> c_94753582, C_9475358<F2> c_94753583
    ) {
        return new C_5119210<>(
            Cartesian.Mu.f_6357125,
            C_3580359.m_3054816(c_9475358, c_94753582),
            C_3580359.m_3054816(c_94753583, c_94753582),
            c_9475358,
            c_94753583,
            new Proj1<>()
        );
    }

    public static <F, G, G2> C_5119210<C_3327223<F, G>, C_3327223<F, G2>, G, G2> m_1576388(
        C_9475358<F> c_9475358, C_9475358<G> c_94753582, C_9475358<G2> c_94753583
    ) {
        return new C_5119210<>(
            Cartesian.Mu.f_6357125,
            C_3580359.m_3054816(c_9475358, c_94753582),
            C_3580359.m_3054816(c_9475358, c_94753583),
            c_94753582,
            c_94753583,
            new Proj2<>()
        );
    }

    public static <F, G, F2> C_5119210<C_6158535<F, G>, C_6158535<F2, G>, F, F2> m_8743482(
        C_9475358<F> c_9475358, C_9475358<G> c_94753582, C_9475358<F2> c_94753583
    ) {
        return new C_5119210<>(
            Cocartesian.Mu.f_4765986,
            C_3580359.m_4619582(c_9475358, c_94753582),
            C_3580359.m_4619582(c_94753583, c_94753582),
            c_9475358,
            c_94753583,
            new Inj1<>()
        );
    }

    public static <F, G, G2> C_5119210<C_6158535<F, G>, C_6158535<F, G2>, G, G2> m_3467056(
        C_9475358<F> c_9475358, C_9475358<G> c_94753582, C_9475358<G2> c_94753583
    ) {
        return new C_5119210<>(
            Cocartesian.Mu.f_4765986,
            C_3580359.m_4619582(c_9475358, c_94753582),
            C_3580359.m_4619582(c_9475358, c_94753583),
            c_94753582,
            c_94753583,
            new Inj2<>()
        );
    }

    public static <K, V, K2> C_5119210<List<C_3327223<K, V>>, List<C_3327223<K2, V>>, K, K2> m_1474511(
        C_9475358<K> c_9475358, C_9475358<K2> c_94753582, C_9475358<V> c_94753583
    ) {
        return new C_5119210<>(
            TraversalP.Mu.f_4082553,
            C_3580359.m_3404371(c_9475358, c_94753583),
            C_3580359.m_3404371(c_94753582, c_94753583),
            c_9475358,
            c_94753582,
            new ListTraversal<C_3327223<F, G>, C_3327223<F2, G>>().m_8115087(Optics.m_9153489())
        );
    }

    public static <K, V, V2> C_5119210<List<C_3327223<K, V>>, List<C_3327223<K, V2>>, V, V2> m_7589565(
        C_9475358<K> c_9475358, C_9475358<V> c_94753582, C_9475358<V2> c_94753583
    ) {
        return new C_5119210<>(
            TraversalP.Mu.f_4082553,
            C_3580359.m_3404371(c_9475358, c_94753582),
            C_3580359.m_3404371(c_9475358, c_94753583),
            c_94753582,
            c_94753583,
            new ListTraversal<C_3327223<F, G>, C_3327223<F, G2>>().m_8115087(Optics.m_8615093())
        );
    }

    public static <A, B> C_5119210<List<A>, List<B>, A, B> m_8319253(C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return new C_5119210<>(
            TraversalP.Mu.f_4082553, C_3580359.m_5294473(c_9475358), C_3580359.m_5294473(c_94753582), c_9475358, c_94753582, new ListTraversal<>()
        );
    }

    public static <K, A, B> C_5119210<C_3327223<K, ?>, C_3327223<K, ?>, A, B> m_0178185(
        C_9100291.C_1267420<K> c_1267420, K object, C_9475358<A> c_9475358, C_9475358<B> c_94753582
    ) {
        if (!Objects.equals(c_1267420.m_9153264().get(object), c_9475358)) {
            throw new IllegalArgumentException("Focused type doesn't match.");
        }

        Map<K, C_9475358<?>> map = Maps.newHashMap(c_1267420.m_9153264());
        map.put(object, c_94753582);
        C_9475358<C_3327223<K, ?>> c_94753583 = C_3580359.m_7184550(c_1267420.m_0999947(), c_1267420.m_8659026(), map);
        return new C_5119210<>(Cocartesian.Mu.f_4765986, c_1267420, c_94753583, c_9475358, c_94753582, new InjTagged<>(object));
    }
}

