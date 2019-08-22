package net.minecraft.util;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;

public interface Actor<Msg> extends AutoCloseable {
    String getName();

    void send(Msg object);

    @Override
    default void close() {
    }

    default <Source> CompletableFuture<Source> createAndSendFutureActor(Function<? super Actor<Source>, ? extends Msg> function) {
        CompletableFuture<Source> completableFuture = new CompletableFuture<>();
        Msg object = (Msg)function.apply(createConsumerActor("ask future procesor handle", completableFuture::complete));
        this.send(object);
        return completableFuture;
    }

    static <Msg> Actor<Msg> createConsumerActor(final String string, final Consumer<Msg> consumer) {
        return new Actor<Msg>() {
            @Override
            public String getName() {
                return string;
            }

            @Override
            public void send(Msg object) {
                consumer.accept(object);
            }

            @Override
            public String toString() {
                return string;
            }
        };
    }
}

