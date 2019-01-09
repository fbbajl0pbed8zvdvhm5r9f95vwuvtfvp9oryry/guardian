package net.minecraft.unmapped;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;

public interface C_6600273<Msg> extends AutoCloseable {
    String getName();

    void tell(Msg object);

    @Override
    default void close() {
    }

    default <Source> CompletableFuture<Source> m_8404206(Function<? super C_6600273<Source>, ? extends Msg> function) {
        CompletableFuture<Source> completableFuture = new CompletableFuture<>();
        Msg object = (Msg)function.apply(m_8092147("ask future procesor handle", completableFuture::complete));
        this.tell(object);
        return completableFuture;
    }

    static <Msg> C_6600273<Msg> m_8092147(final String string, final Consumer<Msg> consumer) {
        return new C_6600273<Msg>() {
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

