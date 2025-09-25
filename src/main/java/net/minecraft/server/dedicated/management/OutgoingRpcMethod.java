package net.minecraft.server.dedicated.management;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import javax.annotation.Nullable;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public interface OutgoingRpcMethod<Params, Result> {
    String NOTIFICATION_PREFIX = "notification/";

    RpcMethodInfo info();

    OutgoingRpcMethod.Attributes attributes();

    @Nullable
    default JsonElement encodeParams(Params params) {
        return null;
    }

    @Nullable
    default Result decodeResult(JsonElement result) {
        return null;
    }

    static OutgoingRpcMethod.Builder<OutgoingRpcMethod.Simple> createSimpleBuilder() {
        return new OutgoingRpcMethod.Builder<>((methodInfo, attributes) -> {
            if (methodInfo.params().isPresent()) {
                throw new MethodDefintionException("Method defined as not having parameters but is describing them");
            } else if (methodInfo.result().isPresent()) {
                throw new MethodDefintionException("Method defined as not having result but is describing it");
            } else {
                return new OutgoingRpcMethod.Simple(methodInfo, attributes);
            }
        });
    }

    static <Params> OutgoingRpcMethod.Builder<OutgoingRpcMethod.Notification<Params>> createNotificationBuilder(Codec<Params> paramsCodec) {
        return new OutgoingRpcMethod.Builder<>((methodInfo, attributes) -> {
            if (methodInfo.params().isEmpty()) {
                throw new MethodDefintionException("Method defined as having parameters without describing them");
            } else if (methodInfo.result().isPresent()) {
                throw new MethodDefintionException("Method defined as not having result but is describing it");
            } else {
                return new OutgoingRpcMethod.Notification<>(methodInfo, attributes, paramsCodec);
            }
        });
    }

    static <Result> OutgoingRpcMethod.Builder<OutgoingRpcMethod.Parameterless<Result>> createParameterlessBuilder(Codec<Result> resultCodec) {
        return new OutgoingRpcMethod.Builder<>((methodInfo, attributes) -> {
            if (methodInfo.params().isPresent()) {
                throw new MethodDefintionException("Method defined as not having parameters but is describing them");
            } else if (methodInfo.result().isEmpty()) {
                throw new MethodDefintionException("Method lacks result");
            } else {
                return new OutgoingRpcMethod.Parameterless<>(methodInfo, attributes, resultCodec);
            }
        });
    }

    static <Params, Result> OutgoingRpcMethod.Builder<OutgoingRpcMethod.Parameterized<Params, Result>> createParameterizedBuilder(
        Codec<Params> paramsCodec, Codec<Result> resultCodec
    ) {
        return new OutgoingRpcMethod.Builder<>((methodInfo, attributes) -> {
            if (methodInfo.params().isEmpty()) {
                throw new MethodDefintionException("Method defined as having parameters without describing them");
            } else if (methodInfo.result().isEmpty()) {
                throw new MethodDefintionException("Method lacks result");
            } else {
                return new OutgoingRpcMethod.Parameterized<>(methodInfo, attributes, paramsCodec, resultCodec);
            }
        });
    }

    record Attributes(boolean discoverable) {
    }

    class Builder<T extends OutgoingRpcMethod<?, ?>> {
        public static final OutgoingRpcMethod.Attributes DEFAULT_ATTRIBUTES = new OutgoingRpcMethod.Attributes(true);
        private final OutgoingRpcMethod.Factory<T> factory;
        private String description = "";
        @Nullable
        private RpcRequestParameter requestParameter;
        @Nullable
        private RpcResponseResult responseResult;

        public Builder(OutgoingRpcMethod.Factory<T> factory) {
            this.factory = factory;
        }

        public OutgoingRpcMethod.Builder<T> description(String description) {
            this.description = description;
            return this;
        }

        public OutgoingRpcMethod.Builder<T> responseResult(RpcResponseResult responseResult) {
            this.responseResult = responseResult;
            return this;
        }

        public OutgoingRpcMethod.Builder<T> requestParameter(RpcRequestParameter requestParameter) {
            this.requestParameter = requestParameter;
            return this;
        }

        private T build() {
            RpcMethodInfo rpcMethodInfo = new RpcMethodInfo(this.description, this.requestParameter, this.responseResult);
            return this.factory.create(rpcMethodInfo, DEFAULT_ATTRIBUTES);
        }

        public RegistryEntry.Reference<T> buildAndRegisterVanilla(String path) {
            return this.buildAndRegister(Identifier.ofVanilla("notification/" + path));
        }

        private RegistryEntry.Reference<T> buildAndRegister(Identifier id) {
            return Registry.registerReference(Registries.OUTGOING_RPC_METHOD, id, this.build());
        }
    }

    @FunctionalInterface
    interface Factory<T extends OutgoingRpcMethod<?, ?>> {
        T create(RpcMethodInfo methodInfo, OutgoingRpcMethod.Attributes attributes);
    }

    record Notification<Params>(RpcMethodInfo info, OutgoingRpcMethod.Attributes attributes, Codec<Params> paramsCodec)
        implements OutgoingRpcMethod<Params, Void> {
        @Nullable
        @Override
        public JsonElement encodeParams(Params params) {
            return this.paramsCodec.encodeStart(JsonOps.INSTANCE, params).getOrThrow();
        }
    }

    record Parameterized<Params, Result>(RpcMethodInfo info, OutgoingRpcMethod.Attributes attributes, Codec<Params> paramsCodec, Codec<Result> resultCodec)
        implements OutgoingRpcMethod<Params, Result> {
        @Nullable
        @Override
        public JsonElement encodeParams(Params params) {
            return this.paramsCodec.encodeStart(JsonOps.INSTANCE, params).getOrThrow();
        }

        @Override
        public Result decodeResult(JsonElement result) {
            return this.resultCodec.parse(JsonOps.INSTANCE, result).getOrThrow();
        }
    }

    record Parameterless<Result>(RpcMethodInfo info, OutgoingRpcMethod.Attributes attributes, Codec<Result> resultCodec)
        implements OutgoingRpcMethod<Void, Result> {
        @Override
        public Result decodeResult(JsonElement result) {
            return this.resultCodec.parse(JsonOps.INSTANCE, result).getOrThrow();
        }
    }

    record Simple(RpcMethodInfo info, OutgoingRpcMethod.Attributes attributes) implements OutgoingRpcMethod<Void, Void> {
    }
}

