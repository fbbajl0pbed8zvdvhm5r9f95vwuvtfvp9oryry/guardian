package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;
import net.minecraft.util.datafix.optics.Optic;

public abstract class C_14737447 {
    private static final C_63418476<?> f_42358298 = new C_63418476();

    public static <A, B, C> C_40598989<C_33132821<Object, A, C>> m_04673352(
        C_50967849<B> c_50967849, C_40598989<C_33132821<Object, B, C>> c_40598989, C_40598989<C_33132821<Object, A, B>> c_405989892
    ) {
        if (Objects.equals(c_40598989, m_39427980())) {
            return c_405989892;
        } else {
            return Objects.equals(c_405989892, m_39427980()) ? c_40598989 : new C_96297085<>((C_50967849<C>)c_50967849, c_40598989, c_405989892);
        }
    }

    public static <A, B> C_40598989<C_33132821<Object, A, B>> m_17945705(String string, Function<C_30519644<?>, C_84040674<A, B>> function) {
        return new C_07947477<>(string, function);
    }

    public static <A, B> C_40598989<B> m_11802624(C_40598989<C_33132821<Object, A, B>> c_40598989, C_40598989<A> c_405989892, C_50967849<A> c_50967849) {
        return new C_58746328<>(c_40598989, c_405989892, c_50967849);
    }

    public static <P, Proof, S, T, A, B> C_40598989<C_33132821<Object, C_33132821<P, A, B>, C_33132821<P, S, T>>> m_75682841(
        Optic<? super Proof, S, T, A, B> optic, C_79245188<? extends Proof, P> c_79245188
    ) {
        return new C_86525213<>(optic, c_79245188);
    }

    public static <S, T, A, B> C_40598989<C_33132821<Object, C_33132821<Object, A, B>, C_33132821<Object, S, T>>> m_06555678(
        Optic<? super C_84040674.C_02564549.C_08227661, S, T, A, B> optic
    ) {
        return new C_86525213<>(optic, C_84040674.C_02564549.INSTANCE);
    }

    public static <A> C_40598989<C_33132821<Object, A, A>> m_70395040(C_38778525.C_10384424<A> c_10384424) {
        return new C_09761445<>(c_10384424);
    }

    public static <A, B> C_40598989<C_33132821<Object, A, B>> m_53409124(
        C_38778525.C_10384424<A> c_10384424, C_14068168<?, B> c_14068168, C_84002844 c_84002844, int i
    ) {
        return new C_28483790<>(c_10384424, c_14068168, c_84002844, i);
    }

    public static <A> C_40598989<C_33132821<Object, A, A>> m_39427980() {
        return (C_40598989<C_33132821<Object, A, A>>)f_42358298;
    }
}

