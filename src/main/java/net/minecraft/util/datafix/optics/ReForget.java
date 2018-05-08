package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;
import net.minecraft.util.datafix.optics.profunctors.ReCartesian;

interface ReForget<R, A, B> extends C_33132821<ReForget.Mu<R>, A, B> {
    static <R, A, B> ReForget<R, A, B> m_58444765(C_33132821<ReForget.Mu<R>, A, B> c_33132821) {
        return (ReForget<R, A, B>)c_33132821;
    }

    B m_92492278(R object);

    final class Instance<R>
        implements C_79245188<ReForget.Instance.Mu<R>, ReForget.Mu<R>>,
        Cocartesian<ReForget.Mu<R>, ReForget.Instance.Mu<R>>,
        ReCartesian<ReForget.Mu<R>, ReForget.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<ReForget.Mu<R>, A, B>, C_33132821<ReForget.Mu<R>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> (C_33132821<ReForget.Mu<R>, C, D>)Optics.m_06003517(
                object -> (B)function2.apply(ReForget.m_58444765(c_33132821).m_92492278(object))
            );
        }

        @Override
        public <A, B, C> C_33132821<ReForget.Mu<R>, A, B> m_98840219(C_33132821<ReForget.Mu<R>, C_16692459<A, C>, C_16692459<B, C>> c_33132821) {
            return Optics.m_06003517(object -> ReForget.m_58444765(c_33132821).m_92492278(object).m_91473050());
        }

        @Override
        public <A, B, C> C_33132821<ReForget.Mu<R>, A, B> m_06013200(C_33132821<ReForget.Mu<R>, C_16692459<C, A>, C_16692459<C, B>> c_33132821) {
            return Optics.m_06003517(object -> ReForget.m_58444765(c_33132821).m_92492278(object).m_43755248());
        }

        @Override
        public <A, B, C> C_33132821<ReForget.Mu<R>, C_24124181<A, C>, C_24124181<B, C>> m_85591951(C_33132821<ReForget.Mu<R>, A, B> c_33132821) {
            return Optics.m_06003517(object -> (C_24124181<B, C>)C_24124181.m_30981803(ReForget.m_58444765(c_33132821).m_92492278(object)));
        }

        @Override
        public <A, B, C> C_33132821<ReForget.Mu<R>, C_24124181<C, A>, C_24124181<C, B>> m_63119268(C_33132821<ReForget.Mu<R>, A, B> c_33132821) {
            return Optics.m_06003517(object -> C_24124181.m_35805582(ReForget.m_58444765(c_33132821).m_92492278(object)));
        }

        static final class Mu<R> implements Cocartesian.Mu, ReCartesian.Mu {
        }
    }

    final class Mu<R> {
    }
}

