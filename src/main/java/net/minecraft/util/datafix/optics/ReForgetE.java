package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;

interface ReForgetE<R, A, B> extends C_33132821<ReForgetE.Mu<R>, A, B> {
    static <R, A, B> ReForgetE<R, A, B> m_93383087(C_33132821<ReForgetE.Mu<R>, A, B> c_33132821) {
        return (ReForgetE<R, A, B>)c_33132821;
    }

    B m_47361034(C_24124181<A, R> c_24124181);

    final class Instance<R> implements C_79245188<ReForgetE.Instance.Mu<R>, ReForgetE.Mu<R>>, Cocartesian<ReForgetE.Mu<R>, ReForgetE.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<ReForgetE.Mu<R>, A, B>, C_33132821<ReForgetE.Mu<R>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> (C_33132821<ReForgetE.Mu<R>, C, D>)Optics.m_48783019("dimap", c_24124181 -> {
                C_24124181<A, R> c_241241812 = c_24124181.m_56666845(function);
                B object = ReForgetE.<R, A, B>m_93383087(c_33132821).m_47361034(c_241241812);
                return (B)function2.apply(object);
            });
        }

        @Override
        public <A, B, C> C_33132821<ReForgetE.Mu<R>, C_24124181<A, C>, C_24124181<B, C>> m_85591951(C_33132821<ReForgetE.Mu<R>, A, B> c_33132821) {
            ReForgetE<R, A, B> reForgetE = ReForgetE.m_93383087(c_33132821);
            return Optics.m_48783019(
                "left",
                c_24124181 -> c_24124181.m_85412209(
                    c_24124181x -> c_24124181x.m_85412209(
                        object -> (C_24124181<B, C>)C_24124181.m_30981803(reForgetE.m_47361034(C_24124181.m_30981803((A)object))), C_24124181::m_35805582
                    ),
                    object -> (C_24124181<B, C>)C_24124181.m_30981803(reForgetE.m_47361034(C_24124181.m_35805582((R)object)))
                )
            );
        }

        @Override
        public <A, B, C> C_33132821<ReForgetE.Mu<R>, C_24124181<C, A>, C_24124181<C, B>> m_63119268(C_33132821<ReForgetE.Mu<R>, A, B> c_33132821) {
            ReForgetE<R, A, B> reForgetE = ReForgetE.m_93383087(c_33132821);
            return Optics.m_48783019(
                "right",
                c_24124181 -> c_24124181.m_85412209(
                    c_24124181x -> c_24124181x.m_85412209(
                        C_24124181::m_30981803, object -> C_24124181.m_35805582(reForgetE.m_47361034(C_24124181.m_30981803((A)object)))
                    ),
                    object -> C_24124181.m_35805582(reForgetE.m_47361034(C_24124181.m_35805582((R)object)))
                )
            );
        }

        static final class Mu<R> implements Cocartesian.Mu {
        }
    }

    final class Mu<R> {
    }
}

