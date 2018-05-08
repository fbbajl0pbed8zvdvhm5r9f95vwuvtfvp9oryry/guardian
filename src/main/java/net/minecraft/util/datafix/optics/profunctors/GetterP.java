package net.minecraft.util.datafix.optics.profunctors;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;

public interface GetterP<P, Mu extends GetterP.Mu> extends Bicontravariant<P, Mu>, Profunctor<P, Mu> {
    static <P, Proof extends GetterP.Mu> GetterP<P, Proof> unbox(C_5938125<Proof, P> c_5938125) {
        return (GetterP<P, Proof>)c_5938125;
    }

    default <A, B, C> C_0991312<P, C, A> secondPhantom(C_0991312<P, C, B> c_0991312) {
        return this.cimap(() -> this.rmap(c_0991312, object -> (Void)null), Function.identity(), object -> null);
    }

    interface Mu extends Bicontravariant.Mu, Profunctor.Mu {
    }
}

