package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_52354803;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;

public interface Forget<R, A, B> extends C_33132821<Object<R>, A, B> {
    static <R, A, B> Forget<R, A, B> m_75860467(C_33132821<Object<R>, A, B> c_33132821) {
        return (Forget<R, A, B>)c_33132821;
    }

    R m_76089865(A object);

    final class Instance<R>
        implements C_79245188<Forget.Instance.Mu<R>, Object<R>>,
        Cartesian<Object<R>, Forget.Instance.Mu<R>>,
        C_52354803<Object<R>, Forget.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<Object<R>, A, B>, C_33132821<Object<R>, C, D>> m_55557483(Function<C, A> function, Function<B, D> function2) {
            return c_33132821 -> (C_33132821<Object<R>, C, D>)Optics.m_40445910(
                object -> Forget.<R, A, B>m_75860467(c_33132821).m_76089865(function.apply((C)object))
            );
        }

        @Override
        public <A, B, C> C_33132821<Object<R>, C_16692459<A, C>, C_16692459<B, C>> m_96082902(C_33132821<Object<R>, A, B> c_33132821) {
            return Optics.m_40445910(c_16692459 -> Forget.<R, A, B>m_75860467(c_33132821).m_76089865(c_16692459.m_91473050()));
        }

        public static final class Mu<R> implements Cartesian.Mu, C_52354803.C_43734705 {
        }
    }
}

