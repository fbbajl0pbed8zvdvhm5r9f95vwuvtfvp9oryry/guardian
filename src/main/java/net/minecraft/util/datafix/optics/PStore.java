package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_9742686;

interface PStore<I, J, X> extends C_5938125<PStore.Mu<I, J>, X> {
    static <I, J, X> PStore<I, J, X> unbox(C_5938125<PStore.Mu<I, J>, X> c_5938125) {
        return (PStore<I, J, X>)c_5938125;
    }

    X peek(J object);

    I pos();

    final class Instance<I, J> implements C_9742686<PStore.Mu<I, J>, PStore.Instance.Mu<I, J>> {
        @Override
        public <T, R> C_5938125<PStore.Mu<I, J>, R> map(Function<? super T, ? extends R> function, C_5938125<PStore.Mu<I, J>, T> c_5938125) {
            PStore<I, J, T> pStore = PStore.unbox(c_5938125);
            return Optics.pStore(function.compose(pStore::peek)::apply, pStore::pos);
        }

        public static final class Mu<I, J> {
        }
    }

    final class Mu<I, J> {
    }
}

