package net.minecraft.server.dedicated.management;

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
import net.minecraft.registry.Registries;
import net.minecraft.server.dedicated.management.dispatch.ManagementHandlerDispatcher;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Contract;
import org.slf4j.Logger;

public class ManagementConnectionHandler extends SimpleChannelInboundHandler<JsonElement> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicInteger CONNECTION_ID = new AtomicInteger(0);
    private final ManagementLogger managementLogger;
    private final ManagementConnectionId remote;
    private final ManagementServer managementServer;
    private final Channel channel;
    private final ManagementHandlerDispatcher handlerDispatcher;
    private final AtomicInteger OUTGOING_REQUEST_ID = new AtomicInteger();
    private final Int2ObjectMap<PendingResponse<?>> pendingResponses = Int2ObjectMaps.synchronize(new Int2ObjectOpenHashMap<>());

    public ManagementConnectionHandler(
        Channel channel, ManagementServer managementServer, ManagementHandlerDispatcher handlerDispatcher, ManagementLogger managementLogger
    ) {
        this.remote = ManagementConnectionId.of(CONNECTION_ID.incrementAndGet());
        this.managementServer = managementServer;
        this.handlerDispatcher = handlerDispatcher;
        this.channel = channel;
        this.managementLogger = managementLogger;
    }

    public void processTimeouts() {
        long l = Util.getMeasuringTimeMs();
        this.pendingResponses
            .int2ObjectEntrySet()
            .removeIf(
                responseEntry -> {
                    boolean bl = responseEntry.getValue().shouldTimeout(l);
                    if (bl) {
                        responseEntry.getValue()
                            .resultFuture()
                            .completeExceptionally(
                                new ReadTimeoutException(
                                    "RPC method " + responseEntry.getValue().method().methodInfo().name() + " timed out waiting for response"
                                )
                            );
                    }

                    return bl;
                }
            );
    }

    @Override
    public void channelActive(ChannelHandlerContext context) throws Exception {
        this.managementLogger.logAction(this.remote, "Management connection opened for {}", this.channel.remoteAddress());
        super.channelActive(context);
        this.managementServer.onConnectionOpen(this);
    }

    @Override
    public void channelInactive(ChannelHandlerContext context) throws Exception {
        this.managementLogger.logAction(this.remote, "Management connection closed for {}", this.channel.remoteAddress());
        super.channelInactive(context);
        this.managementServer.onConnectionClose(this);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext context, Throwable throwable) throws Exception {
        if (throwable.getCause() instanceof JsonParseException) {
            this.channel.writeAndFlush(ManagementError.PARSE_ERROR.encode(null, throwable.getMessage()));
        } else {
            super.exceptionCaught(context, throwable);
            this.channel.close().awaitUninterruptibly();
        }
    }

    protected void channelRead0(ChannelHandlerContext channelHandlerContext, JsonElement jsonElement) {
        if (jsonElement.isJsonObject()) {
            JsonObject jsonObject = this.handleMessage(jsonElement.getAsJsonObject());
            if (jsonObject != null) {
                this.channel.writeAndFlush(jsonObject);
            }
        } else {
            this.channel.writeAndFlush(ManagementError.INVALID_REQUEST.encode(null));
        }
    }

    public void sendNotification(OutgoingRpcMethod<Void, ?> method) {
        this.sendRequest(method, null, false);
    }

    public <Params> void sendNotification(OutgoingRpcMethod<Params, ?> method, Params params) {
        this.sendRequest(method, params, false);
    }

    public <Result> CompletableFuture<Result> sendRequest(OutgoingRpcMethod<Void, Result> method) {
        return this.sendRequest(method, null, true);
    }

    public <Params, Result> CompletableFuture<Result> sendRequest(OutgoingRpcMethod<Params, Result> method, Params params) {
        return this.sendRequest(method, params, true);
    }

    @Nullable
    @Contract("_,_,false->null;_,_,true->!null")
    private <Params, Result> CompletableFuture<Result> sendRequest(OutgoingRpcMethod<Params, Result> method, @Nullable Params params, boolean expectResponse) {
        List<JsonElement> list = params != null ? List.of(Objects.requireNonNull(method.encodeParams(params))) : List.of();
        String string = method.methodInfo().name().toString();
        if (expectResponse) {
            CompletableFuture<Result> completableFuture = new CompletableFuture<>();
            int i = this.OUTGOING_REQUEST_ID.incrementAndGet();
            long l = Util.nanoTimeSupplier.get(TimeUnit.MILLISECONDS);
            this.pendingResponses.put(i, new PendingResponse<>(method, completableFuture, l + 5000L));
            this.channel.writeAndFlush(JsonRpc.encodeRequest(i, string, list));
            return completableFuture;
        } else {
            this.channel.writeAndFlush(JsonRpc.encodeRequest(null, string, list));
            return null;
        }
    }

    @Nullable
    private JsonObject handleMessage(JsonObject request) {
        Integer integer = JsonRpc.getId(request);
        String string = JsonRpc.getMethod(request);
        JsonElement jsonElement = JsonRpc.getResult(request);
        JsonElement jsonElement2 = JsonRpc.getParameters(request);
        JsonObject jsonObject = JsonRpc.getError(request);
        if (string != null && jsonElement == null && jsonObject == null) {
            return this.handleRequest(integer, string, jsonElement2);
        } else if (string == null && jsonElement != null && jsonObject == null && integer != null) {
            this.handleResponse(integer, jsonElement);
            return null;
        } else {
            return string == null && jsonElement == null && jsonObject != null
                ? this.handleError(integer, jsonObject)
                : ManagementError.INVALID_REQUEST.encode(integer);
        }
    }

    @Nullable
    private JsonObject handleRequest(@Nullable Integer id, String method, @Nullable JsonElement parameters) {
        try {
            JsonElement jsonElement = this.processRequest(id, method, parameters);
            return jsonElement != null && id != null ? JsonRpc.encodeResult(id, jsonElement) : null;
        } catch (RpcException rpcException) {
            LOGGER.debug("Invalid parameter invocation {}: {}", method, rpcException.getMessage());
            return ManagementError.INVALID_PARAMS.encode(id, rpcException.getMessage());
        } catch (RpcResultException rpcResultException) {
            LOGGER.error("Failed to encode json rpc response {}: {}", method, rpcResultException.getMessage());
            return ManagementError.INTERNAL_ERROR.encode(id, rpcResultException.getMessage());
        } catch (Exception exception) {
            LOGGER.error("Error while dispatching rpc method {}", method, exception);
            return ManagementError.INTERNAL_ERROR.encode(id);
        }
    }

    @Nullable
    public JsonElement processRequest(@Nullable Integer id, String method, @Nullable JsonElement parameters) {
        Identifier identifier = Identifier.tryParse(method);
        if (identifier == null) {
            return ManagementError.INVALID_REQUEST.encode(id, "Failed to parse method value: " + method);
        }

        Optional<IncomingRpcMethod> optional = Registries.INCOMING_RPC_METHOD.getOptionalValue(identifier);
        if (optional.isEmpty()) {
            return ManagementError.METHOD_NOT_FOUND.encode(id, "Method not found: " + method);
        }

        if (optional.get().methodInfo().runOnMainThread()) {
            try {
                return this.handlerDispatcher.<JsonElement>submit(() -> optional.get().handle(this.handlerDispatcher, parameters, this.remote)).join();
            } catch (CompletionException completionException) {
                if (completionException.getCause() instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                } else {
                    throw completionException;
                }
            }
        } else {
            return optional.get().handle(this.handlerDispatcher, parameters, this.remote);
        }
    }

    private void handleResponse(int id, JsonElement result) {
        PendingResponse<?> pendingResponse = this.pendingResponses.remove(id);
        if (pendingResponse == null) {
            LOGGER.warn("Received unknown response (id: {}): {}", id, result);
        } else {
            pendingResponse.handleResponse(result);
        }
    }

    @Nullable
    private JsonObject handleError(@Nullable Integer id, JsonObject error) {
        if (id != null) {
            PendingResponse<?> pendingResponse = this.pendingResponses.remove(id.intValue());
            if (pendingResponse != null) {
                pendingResponse.resultFuture().completeExceptionally(new RpcRemoteErrorException(id, error));
            }
        }

        LOGGER.error("Received error (id: {}): {}", id, error);
        return null;
    }
}

