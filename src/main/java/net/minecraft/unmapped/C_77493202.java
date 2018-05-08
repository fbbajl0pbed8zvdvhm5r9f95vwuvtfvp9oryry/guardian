package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import com.google.common.reflect.TypeToken;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import net.minecraft.util.datafix.optics.Optic;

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
}

