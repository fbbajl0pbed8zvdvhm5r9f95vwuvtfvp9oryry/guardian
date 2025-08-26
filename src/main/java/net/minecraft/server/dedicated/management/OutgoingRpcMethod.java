package net.minecraft.server.dedicated.management;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public interface OutgoingRpcMethod<Params, Result> {
    RpcMethodInfo methodInfo();

    @Nullable
    default JsonElement encodeParams(Params params) {
        return null;
    }

    @Nullable
    default Result decodeResult(JsonElement result) {
        return null;
    }

    static OutgoingRpcMethod.Builder<OutgoingRpcMethod.Simple> createSimpleBuilder() {
        return new OutgoingRpcMethod.Builder<>(OutgoingRpcMethod.Simple::new);
    }

    static <Params> OutgoingRpcMethod.Builder<OutgoingRpcMethod.Notification<Params>> createNotificationBuilder(Codec<Params> paramsCodec) {
        return new OutgoingRpcMethod.Builder<>(methodInfo -> new OutgoingRpcMethod.Notification<>(methodInfo, paramsCodec));
    }

    static <Result> OutgoingRpcMethod.Builder<OutgoingRpcMethod.Parameterless<Result>> createParameterlessBuilder(Codec<Result> resultCodec) {
        return new OutgoingRpcMethod.Builder<>(methodInfo -> new OutgoingRpcMethod.Parameterless<>(methodInfo, resultCodec));
    }

    static <Params, Result> OutgoingRpcMethod.Builder<OutgoingRpcMethod.Parameterized<Params, Result>> createParameterizedBuilder(
        Codec<Params> paramsCodec, Codec<Result> resultCodec
    ) {
        return new OutgoingRpcMethod.Builder<>(methodInfo -> new OutgoingRpcMethod.Parameterized<>(methodInfo, paramsCodec, resultCodec));
    }

    class Builder<T extends OutgoingRpcMethod<?, ?>> {
        private final Function<RpcMethodInfo, T> methodInfo;
        private String description = "";
        @Nullable
        private RpcRequestParameter requestParameter;
        @Nullable
        private RpcResponseResult responseResult;

        public Builder(Function<RpcMethodInfo, T> methodInfo) {
            this.methodInfo = methodInfo;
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

        private T build(String namespace, String path) {
            RpcMethodInfo rpcMethodInfo = new RpcMethodInfo(Identifier.of(namespace, path), this.description, true, true);
            if (this.requestParameter != null) {
                rpcMethodInfo = rpcMethodInfo.withParams(this.requestParameter);
            }

            if (this.responseResult != null) {
                rpcMethodInfo = rpcMethodInfo.withResult(this.responseResult);
            }

            return this.methodInfo.apply(rpcMethodInfo);
        }

        public T buildAndRegister(String namespace, String path) {
            Identifier identifier = Identifier.of(namespace, path);
            return Registry.register(Registries.OUTGOING_RPC_METHOD, identifier, this.build(namespace, path));
        }
    }

    record Notification<Params>(RpcMethodInfo methodInfo, Codec<Params> paramsCodec) implements OutgoingRpcMethod<Params, Void> {
        @Nullable
        @Override
        public JsonElement encodeParams(Params params) {
            return this.paramsCodec.encodeStart(JsonOps.INSTANCE, params).getOrThrow();
        }
    }

    record Parameterized<Params, Result>(RpcMethodInfo methodInfo, Codec<Params> paramsCodec, Codec<Result> resultCodec)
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

    record Parameterless<Result>(RpcMethodInfo methodInfo, Codec<Result> resultCodec) implements OutgoingRpcMethod<Void, Result> {
        @Override
        public Result decodeResult(JsonElement result) {
            return this.resultCodec.parse(JsonOps.INSTANCE, result).getOrThrow();
        }
    }

    record Simple(RpcMethodInfo methodInfo) implements OutgoingRpcMethod<Void, Void> {
    }
}

