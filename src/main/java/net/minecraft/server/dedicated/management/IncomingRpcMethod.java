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
    RpcMethodInfo info();

    IncomingRpcMethod.Attributes attributes();

    JsonElement handle(ManagementHandlerDispatcher dispatcher, @Nullable JsonElement parameters, ManagementConnectionId remote);

    static <Result> IncomingRpcMethod.Builder<IncomingRpcMethod.Parameterless<Result>> createParameterlessBuilder(
        IncomingRpcMethod.ParameterlessHandler<Result> handler, Codec<Result> resultCodec
    ) {
        return new IncomingRpcMethod.Builder<>((methodInfo, attributes) -> new IncomingRpcMethod.Parameterless<>(methodInfo, attributes, resultCodec, handler));
    }

    static <Params, Result> IncomingRpcMethod.Builder<IncomingRpcMethod.Parameterized<Params, Result>> createParameterizedBuilder(
        IncomingRpcMethod.ParameterizedHandler<Params, Result> handler, Codec<Params> paramsCodec, Codec<Result> resultCodec
    ) {
        return new IncomingRpcMethod.Builder<>(
            (methodInfo, attributes) -> new IncomingRpcMethod.Parameterized<>(methodInfo, attributes, paramsCodec, resultCodec, handler)
        );
    }

    static <Result> IncomingRpcMethod.Builder<IncomingRpcMethod.Parameterless<Result>> createParameterlessBuilder(
        Function<ManagementHandlerDispatcher, Result> handler, Codec<Result> resultCodec
    ) {
        return new IncomingRpcMethod.Builder<>(
            (methodInfo, attributes) -> new IncomingRpcMethod.Parameterless<>(
                methodInfo, attributes, resultCodec, (dispatcher, remote) -> handler.apply(dispatcher)
            )
        );
    }

    record Attributes(boolean runOnMainThread, boolean discoverable) {
    }

    class Builder<T extends IncomingRpcMethod> {
        private final IncomingRpcMethod.Factory<T> factory;
        private String description = "";
        @Nullable
        private RpcRequestParameter params;
        @Nullable
        private RpcResponseResult result;
        private boolean runOnMainThread = true;
        private boolean discoverable = true;

        public Builder(IncomingRpcMethod.Factory<T> factory) {
            this.factory = factory;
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

        public T build() {
            RpcMethodInfo rpcMethodInfo = new RpcMethodInfo(this.description, this.params, this.result);
            return this.factory.create(rpcMethodInfo, new IncomingRpcMethod.Attributes(this.discoverable, this.runOnMainThread));
        }

        /**
         * Builds and registers this RPC method under a vanilla identifier.
         * This should only be used by Minecraft to set up vanilla RPC methods.
         */
        public T buildAndRegisterVanilla(Registry<IncomingRpcMethod> registry, String path) {
            return this.buildAndRegister(registry, Identifier.ofVanilla(path));
        }

        private T buildAndRegister(Registry<IncomingRpcMethod> registry, Identifier id) {
            return Registry.register(registry, id, this.build());
        }
    }

    @FunctionalInterface
    interface Factory<T extends IncomingRpcMethod> {
        T create(RpcMethodInfo methodInfo, IncomingRpcMethod.Attributes attributes);
    }

    record Parameterized<Params, Result>(
        RpcMethodInfo info,
        IncomingRpcMethod.Attributes attributes,
        Codec<Params> paramsCodec,
        Codec<Result> resultCodec,
        IncomingRpcMethod.ParameterizedHandler<Params, Result> handler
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

    record Parameterless<Result>(
        RpcMethodInfo info, IncomingRpcMethod.Attributes attributes, Codec<Result> resultCodec, IncomingRpcMethod.ParameterlessHandler<Result> handler
    ) implements IncomingRpcMethod {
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

