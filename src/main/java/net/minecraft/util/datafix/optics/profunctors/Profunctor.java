package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_4637193;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;

public interface Profunctor<P, Mu extends Profunctor.Mu> extends C_4637193<P, Mu> {
    static <P, Proof extends Profunctor.Mu> Profunctor<P, Proof> unbox(C_5938125<Proof, P> c_5938125) {
        return (Profunctor<P, Proof>)c_5938125;
    }

    <A, B, C, D> C_7644056<C_0991312<P, A, B>, C_0991312<P, C, D>> dimap(Function<C, A> function, Function<B, D> function2);

    default <A, B, C, D> C_0991312<P, C, D> dimap(C_0991312<P, A, B> c_0991312, Function<C, A> function, Function<B, D> function2) {
        return this.dimap(function, function2).apply(c_0991312);
    }

    default <A, B, C, D> C_0991312<P, C, D> dimap(Supplier<C_0991312<P, A, B>> supplier, Function<C, A> function, Function<B, D> function2) {
        return this.dimap(function, function2).apply(supplier.get());
    }

    default <A, B, C> C_0991312<P, C, B> lmap(C_0991312<P, A, B> c_0991312, Function<C, A> function) {
        return this.dimap(c_0991312, function, Function.identity());
    }

    default <A, B, D> C_0991312<P, A, D> rmap(C_0991312<P, A, B> c_0991312, Function<B, D> function) {
        return this.dimap(c_0991312, Function.identity(), function);
    }

    interface Mu {
        TypeToken<Profunctor.Mu> TYPE_TOKEN = new TypeToken<Profunctor.Mu>() {};
    }
}

