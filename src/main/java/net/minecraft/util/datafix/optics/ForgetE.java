package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.AffineP;

interface ForgetE<R, A, B> extends C_33132821<ForgetE.Mu<R>, A, B> {
    static <R, A, B> ForgetE<R, A, B> m_78617419(C_33132821<ForgetE.Mu<R>, A, B> c_33132821) {
        return (ForgetE<R, A, B>)c_33132821;
    }

    C_24124181<B, R> m_29288453(A object);

    final class Instance<R> implements C_79245188<ForgetE.Instance.Mu<R>, ForgetE.Mu<R>>, AffineP<ForgetE.Mu<R>, ForgetE.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<ForgetE.Mu<R>, A, B>, C_33132821<ForgetE.Mu<R>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> (C_33132821<ForgetE.Mu<R>, C, D>)Optics.m_53968379(
                object -> ForgetE.<R, A, B>m_78617419(c_33132821).m_29288453(function.apply((C)object)).m_56666845(function2)
            );
        }

        @Override
        public <A, B, C> C_33132821<ForgetE.Mu<R>, C_16692459<A, C>, C_16692459<B, C>> m_96082902(C_33132821<ForgetE.Mu<R>, A, B> c_33132821) {
            return Optics.m_53968379(
                c_16692459 -> ForgetE.m_78617419(c_33132821)
                    .m_29288453(c_16692459.m_91473050())
                    .m_56666845(object -> C_16692459.m_80240729((B)object, (C)c_16692459.m_43755248()))
            );
        }

        @Override
        public <A, B, C> C_33132821<ForgetE.Mu<R>, C_16692459<C, A>, C_16692459<C, B>> m_87047176(C_33132821<ForgetE.Mu<R>, A, B> c_33132821) {
            return Optics.m_53968379(
                c_16692459 -> ForgetE.m_78617419(c_33132821)
                    .m_29288453(c_16692459.m_43755248())
                    .m_56666845(object -> C_16692459.m_80240729((C)c_16692459.m_91473050(), (B)object))
            );
        }

        @Override
        public <A, B, C> C_33132821<ForgetE.Mu<R>, C_24124181<A, C>, C_24124181<B, C>> m_85591951(C_33132821<ForgetE.Mu<R>, A, B> c_33132821) {
            return Optics.m_53968379(
                c_24124181 -> c_24124181.m_85412209(
                    object -> ForgetE.m_78617419(c_33132821).m_29288453((A)object).m_56666845(C_24124181::m_30981803),
                    object -> C_24124181.m_30981803((C_24124181<B, C>)C_24124181.m_35805582(object))
                )
            );
        }

        @Override
        public <A, B, C> C_33132821<ForgetE.Mu<R>, C_24124181<C, A>, C_24124181<C, B>> m_63119268(C_33132821<ForgetE.Mu<R>, A, B> c_33132821) {
            return Optics.m_53968379(
                c_24124181 -> c_24124181.m_85412209(
                    object -> C_24124181.m_30981803((C_24124181<C, B>)C_24124181.m_30981803((C)object)),
                    object -> ForgetE.m_78617419(c_33132821).m_29288453((A)object).m_56666845(C_24124181::m_35805582)
                )
            );
        }

        static final class Mu<R> implements AffineP.Mu {
        }
    }

    final class Mu<R> {
    }
}

