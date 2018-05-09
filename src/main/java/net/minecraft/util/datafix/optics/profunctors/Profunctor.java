package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_4637193;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;

public interface Profunctor<P, Mu extends Profunctor.Mu> extends C_4637193<P, Mu> {
    static <P, Proof extends Profunctor.Mu> Profunctor<P, Proof> m_1814631(C_5938125<Proof, P> c_5938125) {
        return (Profunctor<P, Proof>)c_5938125;
    }

    <A, B, C, D> C_7644056<C_0991312<P, A, B>, C_0991312<P, C, D>> m_9489558(Function<C, A> function, Function<B, D> function2);

    default <A, B, C, D> C_0991312<P, C, D> m_6966947(C_0991312<P, A, B> c_0991312, Function<C, A> function, Function<B, D> function2) {
        return this.m_9489558(function, function2).apply(c_0991312);
    }

    default <A, B, C> C_0991312<P, C, B> m_2507171(C_0991312<P, A, B> c_0991312, Function<C, A> function) {
        return this.m_6966947(c_0991312, function, Function.identity());
    }

    default <A, B, D> C_0991312<P, A, D> m_1929770(C_0991312<P, A, B> c_0991312, Function<B, D> function) {
        return this.m_6966947(c_0991312, Function.identity(), function);
    }

    interface Mu {
        TypeToken<Profunctor.Mu> f_3218631 = new TypeToken<Profunctor.Mu>() {};
    }
}

