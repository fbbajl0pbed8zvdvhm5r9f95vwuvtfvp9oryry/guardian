package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3206928;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;

public interface Forget<R, A, B> extends C_0991312<Object<R>, A, B> {
    static <R, A, B> Forget<R, A, B> unbox(C_0991312<Object<R>, A, B> c_0991312) {
        return (Forget<R, A, B>)c_0991312;
    }

    R run(A object);

    final class Instance<R>
        implements C_5938125<Forget.Instance.Mu<R>, Object<R>>,
        Cartesian<Object<R>, Forget.Instance.Mu<R>>,
        C_3206928<Object<R>, Forget.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Object<R>, A, B>, C_0991312<Object<R>, C, D>> m_9489558(Function<C, A> function, Function<B, D> function2) {
            return c_0991312 -> (C_0991312<Object<R>, C, D>)Optics.m_0831297(object -> Forget.<R, A, B>unbox(c_0991312).run(function.apply((C)object)));
        }

        @Override
        public <A, B, C> C_0991312<Object<R>, C_3327223<A, C>, C_3327223<B, C>> m_6743002(C_0991312<Object<R>, A, B> c_0991312) {
            return Optics.m_0831297(c_3327223 -> Forget.<R, A, B>unbox(c_0991312).run(c_3327223.m_1278000()));
        }

        public static final class Mu<R> implements Cartesian.Mu, C_3206928.C_1712800 {
        }
    }
}

