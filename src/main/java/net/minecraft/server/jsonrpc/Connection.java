package net.minecraft.server.jsonrpc;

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
        } else {
            this.channel.writeAndFlush(JsonRPCErrors.INVALID_REQUEST.create(null));
        }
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
    private JsonObject handleJsonObject(JsonObject jsonObject) {
        Integer integer = JsonRPCUtils.getRequestId(jsonObject);
        String string = JsonRPCUtils.getMethodName(jsonObject);
        JsonElement jsonElement = JsonRPCUtils.getResult(jsonObject);
        JsonElement jsonElement2 = JsonRPCUtils.getParams(jsonObject);
        JsonObject jsonObject2 = JsonRPCUtils.getError(jsonObject);
        if (string != null && jsonElement == null && jsonObject2 == null) {
            return this.handleIncomingRequest(integer, string, jsonElement2);
        } else if (string == null && jsonElement != null && jsonObject2 == null && integer != null) {
            this.handleRequestResponse(integer, jsonElement);
            return null;
        } else {
            return string == null && jsonElement == null && jsonObject2 != null
                ? this.handleError(integer, jsonObject2)
                : JsonRPCErrors.INVALID_REQUEST.create(integer);
        }
    }

    @Nullable
    private JsonObject handleIncomingRequest(@Nullable Integer integer, String string, @Nullable JsonElement jsonElement) {
        try {
            JsonElement jsonElement2 = this.dispatchIncomingRequest(integer, string, jsonElement);
            return jsonElement2 != null && integer != null ? JsonRPCUtils.createResult(integer, jsonElement2) : null;
        } catch (InvalidParameterJsonRpcException invalidParameterJsonRpcException) {
            LOGGER.debug("Invalid parameter invocation {}: {}", string, invalidParameterJsonRpcException.getMessage());
            return JsonRPCErrors.INVALID_PARAMS.create(integer, invalidParameterJsonRpcException.getMessage());
        } catch (EncodeJsonRpcException encodeJsonRpcException) {
            LOGGER.error("Failed to encode json rpc response {}: {}", string, encodeJsonRpcException.getMessage());
            return JsonRPCErrors.INTERNAL_ERROR.create(integer, encodeJsonRpcException.getMessage());
        } catch (Exception exception) {
            LOGGER.error("Error while dispatching rpc method {}", string, exception);
            return JsonRPCErrors.INTERNAL_ERROR.create(integer);
        }
    }

    @Nullable
    public JsonElement dispatchIncomingRequest(@Nullable Integer integer, String string, @Nullable JsonElement jsonElement) {
        ResourceLocation resourceLocation = ResourceLocation.tryParse(string);
        if (resourceLocation == null) {
            return JsonRPCErrors.INVALID_REQUEST.create(integer, "Failed to parse method value: " + string);
        }

        Optional<IncomingRpcMethod> optional = BuiltInRegistries.INCOMING_RPC_METHOD.getOptional(resourceLocation);
        if (optional.isEmpty()) {
            return JsonRPCErrors.METHOD_NOT_FOUND.create(integer, "Method not found: " + string);
        }

        if (optional.get().methodInfo().runOnMainThread()) {
            try {
                return this.minecraftApi.<JsonElement>submit(() -> optional.get().apply(this.minecraftApi, jsonElement, this.clientInfo)).join();
            } catch (CompletionException completionException) {
                if (completionException.getCause() instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                } else {
                    throw completionException;
                }
            }
        } else {
            return optional.get().apply(this.minecraftApi, jsonElement, this.clientInfo);
        }
    }

    private void handleRequestResponse(int i, JsonElement jsonElement) {
        PendingRpcRequest<?> pendingRpcRequest = this.pendingRequests.remove(i);
        if (pendingRpcRequest == null) {
            LOGGER.warn("Received unknown response (id: {}): {}", i, jsonElement);
        } else {
            pendingRpcRequest.accept(jsonElement);
        }
    }

    @Nullable
    private JsonObject handleError(@Nullable Integer integer, JsonObject jsonObject) {
        if (integer != null) {
            PendingRpcRequest<?> pendingRpcRequest = this.pendingRequests.remove(integer.intValue());
            if (pendingRpcRequest != null) {
                pendingRpcRequest.resultFuture().completeExceptionally(new RemoteRpcErrorException(integer, jsonObject));
            }
        }

        LOGGER.error("Received error (id: {}): {}", integer, jsonObject);
        return null;
    }
}

