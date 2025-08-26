package net.minecraft.server.jsonrpc;

import com.google.gson.JsonElement;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public record PendingRpcRequest<Result>(OutgoingRpcMethod<?, Result> method, CompletableFuture<Result> resultFuture, long timeoutTime) {
    public void accept(JsonElement jsonElement) {
        try {
            Result object = this.method.decodeResult(jsonElement);
            this.resultFuture.complete(Objects.requireNonNull(object));
        } catch (Exception exception) {
            this.resultFuture.completeExceptionally(exception);
        }
    }

    public boolean timedOut(long l) {
        return l > this.timeoutTime;
    }
}

