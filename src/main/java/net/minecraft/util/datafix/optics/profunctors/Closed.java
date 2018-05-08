package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;

public interface Closed<P, Mu extends Closed.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends Closed.Mu> Closed<P, Proof> unbox(C_5938125<Proof, P> c_5938125) {
        return (Closed<P, Proof>)c_5938125;
    }

    <A, B, X> C_0991312<P, C_7644056<X, A>, C_7644056<X, B>> closed(C_0991312<P, A, B> c_0991312);

    interface Mu extends Profunctor.Mu {
        TypeToken<Closed.Mu> TYPE_TOKEN = new TypeToken<Closed.Mu>() {};
    }
}

