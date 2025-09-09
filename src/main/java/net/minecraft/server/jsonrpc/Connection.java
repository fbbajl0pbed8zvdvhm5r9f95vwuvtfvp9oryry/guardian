package net.minecraft.server.jsonrpc;

import com.google.common.annotations.VisibleForTesting;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.ReadTimeoutException;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.jsonrpc.methods.EncodeJsonRpcException;
import net.minecraft.server.jsonrpc.methods.InvalidParameterJsonRpcException;
import net.minecraft.server.jsonrpc.methods.InvalidRequestJsonRpcException;
import net.minecraft.server.jsonrpc.methods.MethodNotFoundJsonRpcException;
import net.minecraft.server.jsonrpc.methods.RemoteRpcErrorException;
import org.jetbrains.annotations.Contract;
import org.slf4j.Logger;

public class Connection extends SimpleChannelInboundHandler<JsonElement> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicInteger CONNECTION_ID_COUNTER = new AtomicInteger(0);
    private final JsonRpcLogger jsonRpcLogger;
    private final ClientInfo clientInfo;
    private final ManagementServer managementServer;
    private final Channel channel;
    private final MinecraftApi minecraftApi;
    private final AtomicInteger transactionId = new AtomicInteger();
    private final Int2ObjectMap<PendingRpcRequest<?>> pendingRequests = Int2ObjectMaps.synchronize(new Int2ObjectOpenHashMap<>());

    public Connection(Channel channel, ManagementServer managementServer, MinecraftApi minecraftApi, JsonRpcLogger jsonRpcLogger) {
        this.clientInfo = ClientInfo.of(CONNECTION_ID_COUNTER.incrementAndGet());
        this.managementServer = managementServer;
        this.minecraftApi = minecraftApi;
        this.channel = channel;
        this.jsonRpcLogger = jsonRpcLogger;
    }

    public void tick() {
        long l = Util.getMillis();
        this.pendingRequests
            .int2ObjectEntrySet()
            .removeIf(
                entry -> {
                    boolean bl = entry.getValue().timedOut(l);
                    if (bl) {
                        entry.getValue()
                            .resultFuture()
                            .completeExceptionally(
                                new ReadTimeoutException("RPC method " + entry.getValue().method().methodInfo().name() + " timed out waiting for response")
                            );
                    }

                    return bl;
                }
            );
    }

    @Override
    public void channelActive(ChannelHandlerContext channelHandlerContext) throws Exception {
        this.jsonRpcLogger.log(this.clientInfo, "Management connection opened for {}", this.channel.remoteAddress());
        super.channelActive(channelHandlerContext);
        this.managementServer.onConnected(this);
    }

    @Override
    public void channelInactive(ChannelHandlerContext channelHandlerContext) throws Exception {
        this.jsonRpcLogger.log(this.clientInfo, "Management connection closed for {}", this.channel.remoteAddress());
        super.channelInactive(channelHandlerContext);
        this.managementServer.onDisconnected(this);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) throws Exception {
        if (throwable.getCause() instanceof JsonParseException) {
            this.channel.writeAndFlush(JsonRPCErrors.PARSE_ERROR.create(null, throwable.getMessage()));
        } else {
            super.exceptionCaught(channelHandlerContext, throwable);
            this.channel.close().awaitUninterruptibly();
        }
    }

    protected void channelRead0(ChannelHandlerContext channelHandlerContext, JsonElement jsonElement) {
        if (jsonElement.isJsonObject()) {
            JsonObject jsonObject = this.handleJsonObject(jsonElement.getAsJsonObject());
            if (jsonObject != null) {
                this.channel.writeAndFlush(jsonObject);
            }
        } else if (jsonElement.isJsonArray()) {
            this.channel.writeAndFlush(this.handleBatchRequest(jsonElement.getAsJsonArray().asList()));
        } else {
            this.channel.writeAndFlush(JsonRPCErrors.INVALID_REQUEST.create(null));
        }
    }

    private JsonArray handleBatchRequest(List<JsonElement> list) {
        JsonArray jsonArray = new JsonArray();
        list.stream().map(jsonElement -> this.handleJsonObject(jsonElement.getAsJsonObject())).filter(Objects::nonNull).forEach(jsonArray::add);
        return jsonArray;
    }

    public void sendNotification(OutgoingRpcMethod<Void, ?> outgoingRpcMethod) {
        this.sendRequest(outgoingRpcMethod, null, false);
    }

    public <Params> void sendNotification(OutgoingRpcMethod<Params, ?> outgoingRpcMethod, Params object) {
        this.sendRequest(outgoingRpcMethod, object, false);
    }

    public <Result> CompletableFuture<Result> sendRequest(OutgoingRpcMethod<Void, Result> outgoingRpcMethod) {
        return this.sendRequest(outgoingRpcMethod, null, true);
    }

    public <Params, Result> CompletableFuture<Result> sendRequest(OutgoingRpcMethod<Params, Result> outgoingRpcMethod, Params object) {
        return this.sendRequest(outgoingRpcMethod, object, true);
    }

    @Nullable
    @Contract("_,_,false->null;_,_,true->!null")
    private <Params, Result> CompletableFuture<Result> sendRequest(OutgoingRpcMethod<Params, Result> outgoingRpcMethod, @Nullable Params object, boolean bl) {
        List<JsonElement> list = object != null ? List.of(Objects.requireNonNull(outgoingRpcMethod.encodeParams(object))) : List.of();
        String string = outgoingRpcMethod.methodInfo().name().toString();
        if (bl) {
            CompletableFuture<Result> completableFuture = new CompletableFuture<>();
            int i = this.transactionId.incrementAndGet();
            long l = Util.timeSource.get(TimeUnit.MILLISECONDS);
            this.pendingRequests.put(i, new PendingRpcRequest<>(outgoingRpcMethod, completableFuture, l + 5000L));
            this.channel.writeAndFlush(JsonRPCUtils.createRequest(i, string, list));
            return completableFuture;
        } else {
            this.channel.writeAndFlush(JsonRPCUtils.createRequest(null, string, list));
            return null;
        }
    }

    @Nullable
    @VisibleForTesting
    JsonObject handleJsonObject(JsonObject jsonObject) {
        try {
            JsonElement jsonElement = JsonRPCUtils.getRequestId(jsonObject);
            if (jsonObject.has("id") && jsonElement == null) {
                return JsonRPCErrors.INVALID_REQUEST.create(null, "invalid request id - only String, Number and NULL supported");
            } else {
                String string = JsonRPCUtils.getMethodName(jsonObject);
                JsonElement jsonElement2 = JsonRPCUtils.getResult(jsonObject);
                JsonElement jsonElement3 = JsonRPCUtils.getParams(jsonObject);
                JsonObject jsonObject2 = JsonRPCUtils.getError(jsonObject);
                if (string != null && jsonElement2 == null && jsonObject2 == null) {
                    JsonObject jsonObject3 = this.handleIncomingRequest(jsonElement, string, jsonElement3);
                    return jsonElement == null ? null : jsonObject3;
                } else if (string == null && jsonElement2 != null && jsonObject2 == null && jsonElement != null) {
                    this.handleRequestResponse(jsonElement, jsonElement2);
                    return null;
                } else {
                    return string == null && jsonElement2 == null && jsonObject2 != null
                        ? this.handleError(jsonElement, jsonObject2)
                        : JsonRPCErrors.INVALID_REQUEST.create(jsonElement);
                }
            }
        } catch (Exception exception) {
            LOGGER.error("Error while handling rpc request", exception);
            return JsonRPCErrors.INTERNAL_ERROR.createWithMessage("Unknown error handling request - check server logs for stack trace");
        }
    }

    @Nullable
    private JsonObject handleIncomingRequest(@Nullable JsonElement jsonElement, String string, @Nullable JsonElement jsonElement2) {
        boolean bl = Objects.nonNull(jsonElement);

        try {
            JsonElement jsonElement3 = this.dispatchIncomingRequest(jsonElement, string, jsonElement2);
            return jsonElement3 != null && bl ? JsonRPCUtils.createResult(jsonElement, jsonElement3) : null;
        } catch (InvalidParameterJsonRpcException invalidParameterJsonRpcException) {
            LOGGER.debug("Invalid parameter invocation {}: {}, {}", string, jsonElement2, invalidParameterJsonRpcException.getMessage());
            return bl ? JsonRPCErrors.INVALID_PARAMS.create(jsonElement, invalidParameterJsonRpcException.getMessage()) : null;
        } catch (EncodeJsonRpcException encodeJsonRpcException) {
            LOGGER.error("Failed to encode json rpc response {}: {}", string, encodeJsonRpcException.getMessage());
            return bl ? JsonRPCErrors.INTERNAL_ERROR.create(jsonElement, encodeJsonRpcException.getMessage()) : null;
        } catch (InvalidRequestJsonRpcException invalidRequestJsonRpcException) {
            return bl ? JsonRPCErrors.INVALID_REQUEST.create(jsonElement, invalidRequestJsonRpcException.getMessage()) : null;
        } catch (MethodNotFoundJsonRpcException methodNotFoundJsonRpcException) {
            return bl ? JsonRPCErrors.METHOD_NOT_FOUND.create(jsonElement, methodNotFoundJsonRpcException.getMessage()) : null;
        } catch (Exception exception) {
            LOGGER.error("Error while dispatching rpc method {}", string, exception);
            return bl ? JsonRPCErrors.INTERNAL_ERROR.create(jsonElement) : null;
        }
    }

    @Nullable
    public JsonElement dispatchIncomingRequest(@Nullable JsonElement jsonElement, String string, @Nullable JsonElement jsonElement2) {
        ResourceLocation resourceLocation = ResourceLocation.tryParse(string);
        if (resourceLocation == null) {
            throw new InvalidRequestJsonRpcException("Failed to parse method value: " + string);
        }

        Optional<IncomingRpcMethod> optional = BuiltInRegistries.INCOMING_RPC_METHOD.getOptional(resourceLocation);
        if (optional.isEmpty()) {
            throw new MethodNotFoundJsonRpcException("Method not found: " + string);
        }

        if (optional.get().methodInfo().runOnMainThread()) {
            try {
                return this.minecraftApi.<JsonElement>submit(() -> optional.get().apply(this.minecraftApi, jsonElement2, this.clientInfo)).join();
            } catch (CompletionException completionException) {
                if (completionException.getCause() instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                } else {
                    throw completionException;
                }
            }
        } else {
            return optional.get().apply(this.minecraftApi, jsonElement2, this.clientInfo);
        }
    }

    private void handleRequestResponse(JsonElement jsonElement, JsonElement jsonElement2) {
        PendingRpcRequest<?> pendingRpcRequest = this.pendingRequests.remove(jsonElement.hashCode());
        if (pendingRpcRequest == null) {
            LOGGER.warn("Received unknown response (id: {}): {}", jsonElement, jsonElement2);
        } else {
            pendingRpcRequest.accept(jsonElement2);
        }
    }

    @Nullable
    private JsonObject handleError(@Nullable JsonElement jsonElement, JsonObject jsonObject) {
        if (jsonElement != null) {
            PendingRpcRequest<?> pendingRpcRequest = this.pendingRequests.remove(jsonElement.hashCode());
            if (pendingRpcRequest != null) {
                pendingRpcRequest.resultFuture().completeExceptionally(new RemoteRpcErrorException(jsonElement, jsonObject));
            }
        }

        LOGGER.error("Received error (id: {}): {}", jsonElement, jsonObject);
        return null;
    }
}

