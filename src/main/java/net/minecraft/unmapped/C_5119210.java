package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import com.google.common.reflect.TypeToken;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import net.minecraft.util.datafix.optics.Optic;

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
            builder.build(), this.f_5582379, this.f_1087242, c_5119210.f_2521739, c_5119210.f_1224741, this.m_6143692().composeUnchecked(c_5119210.m_6143692())
        );
    }

    public <Proof2> Optional<Optic<? super Proof2, S, T, A, B>> m_3990808(TypeToken<Proof2> typeToken) {
        return m_1612411(this.f_0604986, typeToken) ? Optional.of((Optic<? super Proof2, S, T, A, B>)this.f_8244702) : Optional.empty();
    }

    public static <Proof2> boolean m_1612411(Collection<TypeToken<? extends Object>> collection, TypeToken<Proof2> typeToken) {
        return collection.stream().allMatch(typeToken2 -> typeToken2.isSupertypeOf(typeToken));
    }
}

