package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;
import net.minecraft.util.datafix.optics.Optic;

public abstract class C_9972680 {
    private static final C_0207054<?> f_8078701 = new C_0207054();

    public static <A, B, C> C_7869828<C_0991312<Object, A, C>> m_1561507(
        C_9475358<B> c_9475358, C_7869828<C_0991312<Object, B, C>> c_7869828, C_7869828<C_0991312<Object, A, B>> c_78698282
    ) {
        if (Objects.equals(c_7869828, m_9652410())) {
            return c_78698282;
        } else {
            return Objects.equals(c_78698282, m_9652410()) ? c_7869828 : new C_3623414<>((C_9475358<C>)c_9475358, c_7869828, c_78698282);
        }
    }

    public static <A, B> C_7869828<C_0991312<Object, A, B>> m_0236570(String string, Function<C_8785082<?>, C_7644056<A, B>> function) {
        return new C_7148833<>(string, function);
    }

    public static <A, B> C_7869828<B> m_6810802(C_7869828<C_0991312<Object, A, B>> c_7869828, C_7869828<A> c_78698282, C_9475358<A> c_9475358) {
        return new C_6381892<>(c_7869828, c_78698282, c_9475358);
    }

    public static <P, Proof, S, T, A, B> C_7869828<C_0991312<Object, C_0991312<P, A, B>, C_0991312<P, S, T>>> m_5373674(
        Optic<? super Proof, S, T, A, B> optic, C_5938125<? extends Proof, P> c_5938125
    ) {
        return new C_1112474<>(optic, c_5938125);
    }

    public static <S, T, A, B> C_7869828<C_0991312<Object, C_0991312<Object, A, B>, C_0991312<Object, S, T>>> m_8806627(
        Optic<? super C_7644056.C_5188625.C_3130873, S, T, A, B> optic
    ) {
        return new C_1112474<>(optic, C_7644056.C_5188625.f_6622061);
    }

    public static <A> C_7869828<C_0991312<Object, A, A>> m_4693783(C_9978253.C_5636018<A> c_5636018) {
        return new C_0052273<>(c_5636018);
    }

    public static <A, B> C_7869828<C_0991312<Object, A, B>> m_2623433(C_9978253.C_5636018<A> c_5636018, C_6024409<?, B> c_6024409, C_2174296 c_2174296, int i) {
        return new C_4966589<>(c_5636018, c_6024409, c_2174296, i);
    }

    public static <A> C_7869828<C_0991312<Object, A, A>> m_9652410() {
        return (C_7869828<C_0991312<Object, A, A>>)f_8078701;
    }
}

