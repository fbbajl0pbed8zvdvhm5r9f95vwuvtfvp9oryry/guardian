package net.minecraft.util.datafix.optics;

import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.AffineP;

public interface ReForgetC<R, A, B> extends C_33132821<Object<R>, A, B> {
    static <R, A, B> ReForgetC<R, A, B> m_26395266(C_33132821<Object<R>, A, B> c_33132821) {
        return (ReForgetC<R, A, B>)c_33132821;
    }

    C_24124181<Function<R, B>, BiFunction<A, R, B>> m_74564700();

    default B m_59949156(A object, R object2) {
        return this.m_74564700().m_85412209(function -> function.apply(object2), biFunction -> biFunction.apply(object, object2));
    }

    final class Instance<R> implements C_79245188<ReForgetC.Instance.C_69331570<R>, Object<R>>, AffineP<Object<R>, ReForgetC.Instance.C_69331570<R>> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<Object<R>, A, B>, C_33132821<Object<R>, C, D>> m_55557483(Function<C, A> function, Function<B, D> function2) {
            return c_33132821 -> (C_33132821<Object<R>, C, D>)Optics.m_61247991(
                "dimap",
                ReForgetC.m_26395266(c_33132821)
                    .m_74564700()
                    .m_85412209(
                        function2xx -> C_24124181.m_30981803(object -> (B)function2.apply((B)function2xx.apply(object))),
                        biFunction -> C_24124181.m_35805582((object, object2) -> (B)function2.apply((B)biFunction.apply(function.apply((C)object), object2)))
                    )
            );
        }

        @Override
        public <A, B, C> C_33132821<Object<R>, C_16692459<A, C>, C_16692459<B, C>> m_96082902(C_33132821<Object<R>, A, B> c_33132821) {
            return Optics.m_61247991(
                "first",
                ReForgetC.m_26395266(c_33132821)
                    .m_74564700()
                    .m_85412209(
                        function -> C_24124181.m_35805582((c_16692459, object) -> C_16692459.m_80240729((B)function.apply(object), c_16692459.m_43755248())),
                        biFunction -> C_24124181.m_35805582(
                            (c_16692459, object) -> C_16692459.m_80240729((B)biFunction.apply(c_16692459.m_91473050(), object), c_16692459.m_43755248())
                        )
                    )
            );
        }

        @Override
        public <A, B, C> C_33132821<Object<R>, C_24124181<A, C>, C_24124181<B, C>> m_85591951(C_33132821<Object<R>, A, B> c_33132821) {
            return Optics.m_61247991(
                "left",
                ReForgetC.m_26395266(c_33132821)
                    .m_74564700()
                    .m_85412209(
                        function -> C_24124181.m_30981803(object -> (C_24124181<B, C>)C_24124181.m_30981803((B)function.apply(object))),
                        biFunction -> C_24124181.m_35805582((c_24124181, object) -> c_24124181.m_56666845(object2 -> (B)biFunction.apply(object2, object)))
                    )
            );
        }

        @Override
        public <A, B, C> C_33132821<Object<R>, C_24124181<C, A>, C_24124181<C, B>> m_63119268(C_33132821<Object<R>, A, B> c_33132821) {
            return Optics.m_61247991(
                "right",
                ReForgetC.m_26395266(c_33132821)
                    .m_74564700()
                    .m_85412209(
                        function -> C_24124181.m_30981803(object -> (C_24124181<C, B>)C_24124181.m_35805582(function.apply(object))),
                        biFunction -> C_24124181.m_35805582((c_24124181, object) -> c_24124181.m_38297500(object2 -> (B)biFunction.apply(object2, object)))
                    )
            );
        }

        public static final class C_69331570<R> implements AffineP.Mu {
        }
    }
}

