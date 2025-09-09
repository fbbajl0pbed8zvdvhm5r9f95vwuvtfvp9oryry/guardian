package net.minecraft.server.dedicated.management;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.registry.Registry;
import net.minecraft.server.dedicated.management.dispatch.ManagementHandlerDispatcher;
import net.minecraft.server.dedicated.management.network.ManagementConnectionId;
import net.minecraft.util.Identifier;

public interface IncomingRpcMethod {
    RpcMethodInfo methodInfo();

    JsonElement handle(ManagementHandlerDispatcher dispatcher, @Nullable JsonElement parameters, ManagementConnectionId remote);

    static <Result> IncomingRpcMethod.Builder<IncomingRpcMethod.Parameterless<Result>> createParameterlessBuilder(
        IncomingRpcMethod.ParameterlessHandler<Result> handler, Codec<Result> resultCodec
    ) {
        return new IncomingRpcMethod.Builder<>(methodInfo -> new IncomingRpcMethod.Parameterless<>(methodInfo, resultCodec, handler));
    }

    static <Params, Result> IncomingRpcMethod.Builder<IncomingRpcMethod.Parameterized<Params, Result>> createParameterizedBuilder(
        IncomingRpcMethod.ParameterizedHandler<Params, Result> handler, Codec<Params> paramsCodec, Codec<Result> resultCodec
    ) {
        return new IncomingRpcMethod.Builder<>(methodInfo -> new IncomingRpcMethod.Parameterized<>(methodInfo, paramsCodec, resultCodec, handler));
    }

    static <Result> IncomingRpcMethod.Builder<IncomingRpcMethod.Parameterless<Result>> createParameterlessBuilder(
        Function<ManagementHandlerDispatcher, Result> handler, Codec<Result> resultCodec
    ) {
        return new IncomingRpcMethod.Builder<>(
            methodInfo -> new IncomingRpcMethod.Parameterless<>(methodInfo, resultCodec, (dispatcher, remote) -> handler.apply(dispatcher))
        );
    }

    class Builder<T extends IncomingRpcMethod> {
        private final Function<RpcMethodInfo, T> build;
        private String description = "";
        @Nullable
        private RpcRequestParameter params;
        @Nullable
        private RpcResponseResult result;
        private boolean runOnMainThread = true;
        private boolean discoverable = true;

        public Builder(Function<RpcMethodInfo, T> build) {
            this.build = build;
        }

        public IncomingRpcMethod.Builder<T> description(String description) {
            this.description = description;
            return this;
        }

        public IncomingRpcMethod.Builder<T> result(RpcResponseResult result) {
            this.result = result;
            return this;
        }

        public IncomingRpcMethod.Builder<T> parameter(RpcRequestParameter parameter) {
            this.params = parameter;
            return this;
        }

        public IncomingRpcMethod.Builder<T> noRequireMainThread() {
            this.runOnMainThread = false;
            return this;
        }

        public IncomingRpcMethod.Builder<T> notDiscoverable() {
            this.discoverable = false;
            return this;
        }

        public T build(String namespace, String path) {
            RpcMethodInfo rpcMethodInfo = new RpcMethodInfo(Identifier.of(namespace, path), this.description, this.discoverable, this.runOnMainThread);
            if (this.params != null) {
                rpcMethodInfo = rpcMethodInfo.withParams(this.params);
            }

            if (this.result != null) {
                rpcMethodInfo = rpcMethodInfo.withResult(this.result);
            }

            return this.build.apply(rpcMethodInfo);
        }

        /**
         * Builds and registers this RPC method under a vanilla identifier.
         * This should only be used by Minecraft to set up vanilla RPC methods.
         */
        public IncomingRpcMethod buildAndRegisterVanilla(Registry<IncomingRpcMethod> registry, String namespace, String method) {
            Identifier identifier = Identifier.ofVanilla(method);
            return Registry.register(registry, identifier, this.build(namespace, method));
        }
    }

    record Parameterized<Params, Result>(
        RpcMethodInfo methodInfo, Codec<Params> paramsCodec, Codec<Result> resultCodec, IncomingRpcMethod.ParameterizedHandler<Params, Result> handler
    ) implements IncomingRpcMethod {
        @Override
        public JsonElement handle(ManagementHandlerDispatcher dispatcher, @Nullable JsonElement parameters, ManagementConnectionId remote) {
            if (parameters != null && parameters.isJsonArray()) {
                JsonArray jsonArray = parameters.getAsJsonArray();
                if (!jsonArray.isEmpty() && jsonArray.size() <= 1) {
                    Params object = this.paramsCodec.parse(JsonOps.INSTANCE, jsonArray.get(0)).getOrThrow(RpcException::new);
                    Result object2 = this.handler.apply(dispatcher, object, remote);
                    return this.resultCodec.encodeStart(JsonOps.INSTANCE, object2).getOrThrow(RpcEncodingException::new);
                } else {
                    throw new RpcException("Expected exactly one element in the params array");
                }
            } else {
                throw new RpcException("Expected params array with exactly one element");
            }
        }
    }

    @FunctionalInterface
    interface ParameterizedHandler<Params, Result> {
        Result apply(ManagementHandlerDispatcher dispatcher, Params params, ManagementConnectionId remote);
    }

    record Parameterless<Result>(RpcMethodInfo methodInfo, Codec<Result> resultCodec, IncomingRpcMethod.ParameterlessHandler<Result> handler)
        implements IncomingRpcMethod {
        @Override
        public JsonElement handle(ManagementHandlerDispatcher dispatcher, @Nullable JsonElement parameters, ManagementConnectionId remote) {
            if (parameters == null || parameters.isJsonArray() && parameters.getAsJsonArray().isEmpty()) {
                Result object = this.handler.apply(dispatcher, remote);
                return this.resultCodec.encodeStart(JsonOps.INSTANCE, object).getOrThrow(RpcException::new);
            } else {
                throw new RpcException("Expected no params, or an empty array");
            }
        }
    }

    @FunctionalInterface
    interface ParameterlessHandler<Result> {
        Result apply(ManagementHandlerDispatcher dispatcher, ManagementConnectionId remote);
    }
}

