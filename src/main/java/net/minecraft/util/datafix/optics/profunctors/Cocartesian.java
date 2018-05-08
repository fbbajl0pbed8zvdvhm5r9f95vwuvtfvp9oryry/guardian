package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3924576;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;

public interface Cocartesian<P, Mu extends Cocartesian.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends Cocartesian.Mu> Cocartesian<P, Proof> unbox(C_5938125<Proof, P> c_5938125) {
        return (Cocartesian<P, Proof>)c_5938125;
    }

    <A, B, C> C_0991312<P, C_6158535<A, C>, C_6158535<B, C>> left(C_0991312<P, A, B> c_0991312);

    default <A, B, C> C_0991312<P, C_6158535<C, A>, C_6158535<C, B>> right(C_0991312<P, A, B> c_0991312) {
        return this.dimap(this.left(c_0991312), C_6158535::m_1197189, C_6158535::m_1197189);
    }

    default FunctorProfunctor<Object, P, FunctorProfunctor.Mu<Object>> toFP() {
        return new FunctorProfunctor<Object, P, FunctorProfunctor.Mu<Object>>() {
            @Override
            public <A, B, F> C_0991312<P, C_5938125<F, A>, C_5938125<F, B>> distribute(C_5938125<? extends Object, F> c_5938125, C_0991312<P, A, B> c_0991312) {
                return this.cap(C_3924576.m_3729545(c_5938125), c_0991312);
            }

            private <A, B, F, C> C_0991312<P, C_5938125<F, A>, C_5938125<F, B>> cap(C_3924576<F, C, ?> c_3924576, C_0991312<P, A, B> c_0991312) {
                return Cocartesian.this.dimap(
                    Cocartesian.this.left(c_0991312), c_5938125 -> C_6158535.m_1375336(c_3924576.m_6993575(c_5938125)), c_3924576::m_6862443
                );
            }
        };
    }

    interface Mu extends Profunctor.Mu {
        TypeToken<Cocartesian.Mu> TYPE_TOKEN = new TypeToken<Cocartesian.Mu>() {};
    }
}

