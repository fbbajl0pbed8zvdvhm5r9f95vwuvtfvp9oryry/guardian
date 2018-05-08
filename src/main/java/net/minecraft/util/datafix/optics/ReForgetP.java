package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.AffineP;

interface ReForgetP<R, A, B> extends C_0991312<ReForgetP.Mu<R>, A, B> {
    static <R, A, B> ReForgetP<R, A, B> unbox(C_0991312<ReForgetP.Mu<R>, A, B> c_0991312) {
        return (ReForgetP<R, A, B>)c_0991312;
    }

    B run(A object, R object2);

    final class Instance<R> implements C_5938125<ReForgetP.Instance.Mu<R>, ReForgetP.Mu<R>>, AffineP<ReForgetP.Mu<R>, ReForgetP.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<ReForgetP.Mu<R>, A, B>, C_0991312<ReForgetP.Mu<R>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> (C_0991312<ReForgetP.Mu<R>, C, D>)Optics.reForgetP("dimap", (object, object2) -> {
                A object3 = function.apply((C)object);
                B object4 = ReForgetP.<R, A, B>unbox(c_0991312).run(object3, object2);
                return (B)function2.apply(object4);
            });
        }

        @Override
        public <A, B, C> C_0991312<ReForgetP.Mu<R>, C_6158535<A, C>, C_6158535<B, C>> left(C_0991312<ReForgetP.Mu<R>, A, B> c_0991312) {
            return Optics.reForgetP("left", (c_6158535, object) -> c_6158535.m_4062417(object2 -> ReForgetP.unbox(c_0991312).run((A)object2, (R)object)));
        }

        @Override
        public <A, B, C> C_0991312<ReForgetP.Mu<R>, C_6158535<C, A>, C_6158535<C, B>> right(C_0991312<ReForgetP.Mu<R>, A, B> c_0991312) {
            return Optics.reForgetP("right", (c_6158535, object) -> c_6158535.m_5724591(object2 -> ReForgetP.unbox(c_0991312).run((A)object2, (R)object)));
        }

        @Override
        public <A, B, C> C_0991312<ReForgetP.Mu<R>, C_3327223<A, C>, C_3327223<B, C>> first(C_0991312<ReForgetP.Mu<R>, A, B> c_0991312) {
            return Optics.reForgetP(
                "first", (c_3327223, object) -> C_3327223.m_4516495(ReForgetP.unbox(c_0991312).run(c_3327223.m_1278000(), object), c_3327223.m_2074969())
            );
        }

        @Override
        public <A, B, C> C_0991312<ReForgetP.Mu<R>, C_3327223<C, A>, C_3327223<C, B>> second(C_0991312<ReForgetP.Mu<R>, A, B> c_0991312) {
            return Optics.reForgetP(
                "second", (c_3327223, object) -> C_3327223.m_4516495(c_3327223.m_1278000(), ReForgetP.unbox(c_0991312).run(c_3327223.m_2074969(), object))
            );
        }

        static final class Mu<R> implements AffineP.Mu {
        }
    }

    final class Mu<R> {
    }
}

