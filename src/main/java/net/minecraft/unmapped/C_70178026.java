package net.minecraft.unmapped;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;

public interface C_70178026<Msg> extends AutoCloseable {
    String getName();

    void tell(Msg object);

    @Override
    default void close() {
    }

    default <Source> CompletableFuture<Source> m_80194412(Function<? super C_70178026<Source>, ? extends Msg> function) {
        CompletableFuture<Source> completableFuture = new CompletableFuture<>();
        Msg object = (Msg)function.apply(m_90575566("ask future procesor handle", completableFuture::complete));
        this.tell(object);
        return completableFuture;
    }

    static <Msg> C_70178026<Msg> m_90575566(final String string, final Consumer<Msg> consumer) {
        return new C_70178026<Msg>() {
            @Override
            public String getName() {
                return string;
            }

            @Override
            public void tell(Msg object) {
                consumer.accept(object);
            }

            @Override
            public String toString() {
                return string;
            }
        };
    }
}

