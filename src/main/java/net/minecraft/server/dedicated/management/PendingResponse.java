package net.minecraft.server.dedicated.management;

import com.google.gson.JsonElement;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public record PendingResponse<Result>(OutgoingRpcMethod<?, Result> method, CompletableFuture<Result> resultFuture, long timeoutTime) {
    public void handleResponse(JsonElement result) {
        try {
            Result object = this.method.decodeResult(result);
            this.resultFuture.complete(Objects.requireNonNull(object));
        } catch (Exception exception) {
            this.resultFuture.completeExceptionally(exception);
        }
    }

    public boolean shouldTimeout(long time) {
        return time > this.timeoutTime;
    }
}

