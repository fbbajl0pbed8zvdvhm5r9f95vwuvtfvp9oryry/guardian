package net.minecraft.util.datafix.optics;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.AffineP;

public interface ForgetOpt<R, A, B> extends C_33132821<ForgetOpt.Mu<R>, A, B> {
    static <R, A, B> ForgetOpt<R, A, B> m_42208359(C_33132821<ForgetOpt.Mu<R>, A, B> c_33132821) {
        return (ForgetOpt<R, A, B>)c_33132821;
    }

    Optional<R> m_21066361(A object);

    final class Instance<R> implements C_79245188<ForgetOpt.Instance.Mu<R>, ForgetOpt.Mu<R>>, AffineP<ForgetOpt.Mu<R>, ForgetOpt.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<ForgetOpt.Mu<R>, A, B>, C_33132821<ForgetOpt.Mu<R>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> (C_33132821<ForgetOpt.Mu<R>, C, D>)Optics.m_49439305(
                object -> ForgetOpt.<R, A, B>m_42208359(c_33132821).m_21066361(function.apply((C)object))
            );
        }

        @Override
        public <A, B, C> C_33132821<ForgetOpt.Mu<R>, C_16692459<A, C>, C_16692459<B, C>> m_96082902(C_33132821<ForgetOpt.Mu<R>, A, B> c_33132821) {
            return Optics.m_49439305(c_16692459 -> ForgetOpt.m_42208359(c_33132821).m_21066361(c_16692459.m_91473050()));
        }

        @Override
        public <A, B, C> C_33132821<ForgetOpt.Mu<R>, C_16692459<C, A>, C_16692459<C, B>> m_87047176(C_33132821<ForgetOpt.Mu<R>, A, B> c_33132821) {
            return Optics.m_49439305(c_16692459 -> ForgetOpt.m_42208359(c_33132821).m_21066361(c_16692459.m_43755248()));
        }

        @Override
        public <A, B, C> C_33132821<ForgetOpt.Mu<R>, C_24124181<A, C>, C_24124181<B, C>> m_85591951(C_33132821<ForgetOpt.Mu<R>, A, B> c_33132821) {
            return Optics.m_49439305(c_24124181 -> c_24124181.m_41650156().flatMap(ForgetOpt.m_42208359(c_33132821)::m_21066361));
        }

        @Override
        public <A, B, C> C_33132821<ForgetOpt.Mu<R>, C_24124181<C, A>, C_24124181<C, B>> m_63119268(C_33132821<ForgetOpt.Mu<R>, A, B> c_33132821) {
            return Optics.m_49439305(c_24124181 -> c_24124181.m_50757618().flatMap(ForgetOpt.m_42208359(c_33132821)::m_21066361));
        }

        public static final class Mu<R> implements AffineP.Mu {
        }
    }

    final class Mu<R> {
    }
}

