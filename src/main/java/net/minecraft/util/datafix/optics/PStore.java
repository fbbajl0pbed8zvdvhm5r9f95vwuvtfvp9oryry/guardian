package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_53536894;
import net.minecraft.unmapped.C_79245188;

interface PStore<I, J, X> extends C_79245188<PStore.Mu<I, J>, X> {
    static <I, J, X> PStore<I, J, X> m_97672601(C_79245188<PStore.Mu<I, J>, X> c_79245188) {
        return (PStore<I, J, X>)c_79245188;
    }

    X m_16999129(J object);

    I m_00734487();

    final class Instance<I, J> implements C_53536894<PStore.Mu<I, J>, PStore.Instance.Mu<I, J>> {
        @Override
        public <T, R> C_79245188<PStore.Mu<I, J>, R> m_10360939(Function<? super T, ? extends R> function, C_79245188<PStore.Mu<I, J>, T> c_79245188) {
            PStore<I, J, T> pStore = PStore.m_97672601(c_79245188);
            return Optics.m_01222742(function.compose(pStore::m_16999129)::apply, pStore::m_00734487);
        }

        public static final class Mu<I, J> {
        }
    }

    final class Mu<I, J> {
    }
}

