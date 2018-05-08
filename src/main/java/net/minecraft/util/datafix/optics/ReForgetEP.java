package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.AffineP;

interface ReForgetEP<R, A, B> extends C_33132821<ReForgetEP.Mu<R>, A, B> {
    static <R, A, B> ReForgetEP<R, A, B> m_52958420(C_33132821<ReForgetEP.Mu<R>, A, B> c_33132821) {
        return (ReForgetEP<R, A, B>)c_33132821;
    }

    B m_91530248(C_24124181<A, C_16692459<A, R>> c_24124181);

    final class Instance<R> implements C_79245188<ReForgetEP.Instance.Mu<R>, ReForgetEP.Mu<R>>, AffineP<ReForgetEP.Mu<R>, ReForgetEP.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<ReForgetEP.Mu<R>, A, B>, C_33132821<ReForgetEP.Mu<R>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> (C_33132821<ReForgetEP.Mu<R>, C, D>)Optics.m_41455508(
                "dimap",
                c_24124181 -> {
                    C_24124181<A, C_16692459<A, R>> c_241241812 = c_24124181.m_63801588(
                        function, c_16692459 -> C_16692459.m_80240729(function.apply((C)c_16692459.m_91473050()), c_16692459.m_43755248())
                    );
                    B object = ReForgetEP.<R, A, B>m_52958420(c_33132821).m_91530248(c_241241812);
                    return (B)function2.apply(object);
                }
            );
        }

        @Override
        public <A, B, C> C_33132821<ReForgetEP.Mu<R>, C_24124181<A, C>, C_24124181<B, C>> m_85591951(C_33132821<ReForgetEP.Mu<R>, A, B> c_33132821) {
            ReForgetEP<R, A, B> reForgetEP = ReForgetEP.m_52958420(c_33132821);
            return Optics.m_41455508(
                "left",
                c_24124181 -> c_24124181.m_85412209(
                    c_24124181x -> (C_24124181<B, C>)c_24124181x.m_56666845(object -> reForgetEP.m_91530248(C_24124181.m_30981803((A)object))),
                    c_16692459 -> c_16692459.m_91473050()
                        .m_56666845(object -> reForgetEP.m_91530248(C_24124181.m_35805582(C_16692459.m_80240729((A)object, c_16692459.m_43755248()))))
                )
            );
        }

        @Override
        public <A, B, C> C_33132821<ReForgetEP.Mu<R>, C_24124181<C, A>, C_24124181<C, B>> m_63119268(C_33132821<ReForgetEP.Mu<R>, A, B> c_33132821) {
            ReForgetEP<R, A, B> reForgetEP = ReForgetEP.m_52958420(c_33132821);
            return Optics.m_41455508(
                "right",
                c_24124181 -> c_24124181.m_85412209(
                    c_24124181x -> c_24124181x.m_38297500(object -> reForgetEP.m_91530248(C_24124181.m_30981803((A)object))),
                    c_16692459 -> c_16692459.m_91473050()
                        .m_38297500(object -> reForgetEP.m_91530248(C_24124181.m_35805582(C_16692459.m_80240729((A)object, c_16692459.m_43755248()))))
                )
            );
        }

        @Override
        public <A, B, C> C_33132821<ReForgetEP.Mu<R>, C_16692459<A, C>, C_16692459<B, C>> m_96082902(C_33132821<ReForgetEP.Mu<R>, A, B> c_33132821) {
            ReForgetEP<R, A, B> reForgetEP = ReForgetEP.m_52958420(c_33132821);
            return Optics.m_41455508(
                "first",
                c_24124181 -> c_24124181.m_85412209(
                    c_16692459 -> C_16692459.m_80240729(reForgetEP.m_91530248(C_24124181.m_30981803(c_16692459.m_91473050())), c_16692459.m_43755248()),
                    c_16692459 -> C_16692459.m_80240729(
                        reForgetEP.m_91530248(C_24124181.m_35805582(C_16692459.m_80240729(c_16692459.m_91473050().m_91473050(), c_16692459.m_43755248()))),
                        c_16692459.m_91473050().m_43755248()
                    )
                )
            );
        }

        @Override
        public <A, B, C> C_33132821<ReForgetEP.Mu<R>, C_16692459<C, A>, C_16692459<C, B>> m_87047176(C_33132821<ReForgetEP.Mu<R>, A, B> c_33132821) {
            ReForgetEP<R, A, B> reForgetEP = ReForgetEP.m_52958420(c_33132821);
            return Optics.m_41455508(
                "second",
                c_24124181 -> c_24124181.m_85412209(
                    c_16692459 -> C_16692459.m_80240729(c_16692459.m_91473050(), reForgetEP.m_91530248(C_24124181.m_30981803(c_16692459.m_43755248()))),
                    c_16692459 -> C_16692459.m_80240729(
                        c_16692459.m_91473050().m_91473050(),
                        reForgetEP.m_91530248(C_24124181.m_35805582(C_16692459.m_80240729(c_16692459.m_91473050().m_43755248(), c_16692459.m_43755248())))
                    )
                )
            );
        }

        static final class Mu<R> implements AffineP.Mu {
        }
    }

    final class Mu<R> {
    }
}

