package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.AffineP;

interface ReForgetP<R, A, B> extends C_33132821<ReForgetP.Mu<R>, A, B> {
    static <R, A, B> ReForgetP<R, A, B> m_07821340(C_33132821<ReForgetP.Mu<R>, A, B> c_33132821) {
        return (ReForgetP<R, A, B>)c_33132821;
    }

    B m_12152099(A object, R object2);

    final class Instance<R> implements C_79245188<ReForgetP.Instance.Mu<R>, ReForgetP.Mu<R>>, AffineP<ReForgetP.Mu<R>, ReForgetP.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<ReForgetP.Mu<R>, A, B>, C_33132821<ReForgetP.Mu<R>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> (C_33132821<ReForgetP.Mu<R>, C, D>)Optics.m_21328732("dimap", (object, object2) -> {
                A object3 = function.apply((C)object);
                B object4 = ReForgetP.<R, A, B>m_07821340(c_33132821).m_12152099(object3, object2);
                return (B)function2.apply(object4);
            });
        }

        @Override
        public <A, B, C> C_33132821<ReForgetP.Mu<R>, C_24124181<A, C>, C_24124181<B, C>> m_85591951(C_33132821<ReForgetP.Mu<R>, A, B> c_33132821) {
            return Optics.m_21328732(
                "left", (c_24124181, object) -> c_24124181.m_56666845(object2 -> ReForgetP.m_07821340(c_33132821).m_12152099((A)object2, (R)object))
            );
        }

        @Override
        public <A, B, C> C_33132821<ReForgetP.Mu<R>, C_24124181<C, A>, C_24124181<C, B>> m_63119268(C_33132821<ReForgetP.Mu<R>, A, B> c_33132821) {
            return Optics.m_21328732(
                "right", (c_24124181, object) -> c_24124181.m_38297500(object2 -> ReForgetP.m_07821340(c_33132821).m_12152099((A)object2, (R)object))
            );
        }

        @Override
        public <A, B, C> C_33132821<ReForgetP.Mu<R>, C_16692459<A, C>, C_16692459<B, C>> m_96082902(C_33132821<ReForgetP.Mu<R>, A, B> c_33132821) {
            return Optics.m_21328732(
                "first",
                (c_16692459, object) -> C_16692459.m_80240729(
                    ReForgetP.m_07821340(c_33132821).m_12152099(c_16692459.m_91473050(), object), c_16692459.m_43755248()
                )
            );
        }

        @Override
        public <A, B, C> C_33132821<ReForgetP.Mu<R>, C_16692459<C, A>, C_16692459<C, B>> m_87047176(C_33132821<ReForgetP.Mu<R>, A, B> c_33132821) {
            return Optics.m_21328732(
                "second",
                (c_16692459, object) -> C_16692459.m_80240729(
                    c_16692459.m_91473050(), ReForgetP.m_07821340(c_33132821).m_12152099(c_16692459.m_43755248(), object)
                )
            );
        }

        static final class Mu<R> implements AffineP.Mu {
        }
    }

    final class Mu<R> {
    }
}

