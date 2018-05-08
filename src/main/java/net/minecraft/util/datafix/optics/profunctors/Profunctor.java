package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_69684735;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;

public interface Profunctor<P, Mu extends Profunctor.Mu> extends C_69684735<P, Mu> {
    static <P, Proof extends Profunctor.Mu> Profunctor<P, Proof> m_39627321(C_79245188<Proof, P> c_79245188) {
        return (Profunctor<P, Proof>)c_79245188;
    }

    <A, B, C, D> C_84040674<C_33132821<P, A, B>, C_33132821<P, C, D>> m_55557483(Function<C, A> function, Function<B, D> function2);

    default <A, B, C, D> C_33132821<P, C, D> m_65897059(C_33132821<P, A, B> c_33132821, Function<C, A> function, Function<B, D> function2) {
        return this.m_55557483(function, function2).apply(c_33132821);
    }

    default <A, B, C, D> C_33132821<P, C, D> m_23209630(Supplier<C_33132821<P, A, B>> supplier, Function<C, A> function, Function<B, D> function2) {
        return this.m_55557483(function, function2).apply(supplier.get());
    }

    default <A, B, C> C_33132821<P, C, B> m_11236537(C_33132821<P, A, B> c_33132821, Function<C, A> function) {
        return this.m_65897059(c_33132821, function, Function.identity());
    }

    default <A, B, D> C_33132821<P, A, D> m_90017703(C_33132821<P, A, B> c_33132821, Function<B, D> function) {
        return this.m_65897059(c_33132821, Function.identity(), function);
    }

    interface Mu {
        TypeToken<Profunctor.Mu> f_93862416 = new TypeToken<Profunctor.Mu>() {};
    }
}

