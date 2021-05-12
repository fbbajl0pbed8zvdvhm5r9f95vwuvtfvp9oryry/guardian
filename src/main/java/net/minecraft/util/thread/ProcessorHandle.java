package net.minecraft.util.thread;

import com.mojang.datafixers.util.Either;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;

public interface ProcessorHandle<Msg> extends AutoCloseable {
    String name();

    void tell(Msg var1);

    default void close() {
    }

    default <Source> CompletableFuture<Source> ask(Function<? super ProcessorHandle<Source>, ? extends Msg> function) {
        CompletableFuture<Source> completableFuture = new CompletableFuture();
        Objects.requireNonNull(completableFuture);
        Msg object = function.apply(of("ask future procesor handle", completableFuture::complete));
        this.tell(object);
        return completableFuture;
    }

    default <Source> CompletableFuture<Source> askEither(Function<? super ProcessorHandle<Either<Source, Exception>>, ? extends Msg> function) {
        CompletableFuture<Source> completableFuture = new CompletableFuture();
        Msg object = function.apply(of("ask future procesor handle", (either) -> {
            Objects.requireNonNull(completableFuture);
            either.ifLeft(completableFuture::complete);
            Objects.requireNonNull(completableFuture);
            either.ifRight(completableFuture::completeExceptionally);
        }));
        this.tell(object);
        return completableFuture;
    }

    static <Msg> ProcessorHandle<Msg> of(final String string, final Consumer<Msg> consumer) {
        return new ProcessorHandle<Msg>() {
            public String name() {
                return string;
            }

            public void tell(Msg object) {
                consumer.accept(object);
            }

            public String toString() {
                return string;
            }
        };
    }
}

