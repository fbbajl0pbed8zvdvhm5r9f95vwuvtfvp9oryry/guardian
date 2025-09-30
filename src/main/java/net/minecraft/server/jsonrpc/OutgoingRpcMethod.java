package net.minecraft.server.jsonrpc;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.jsonrpc.api.MethodInfo;
import net.minecraft.server.jsonrpc.api.ParamInfo;
import net.minecraft.server.jsonrpc.api.ResultInfo;
import net.minecraft.server.jsonrpc.methods.IllegalMethodDefinitionException;

public interface OutgoingRpcMethod<Params, Result> {
    String NOTIFICATION_PREFIX = "notification/";

    MethodInfo info();

    OutgoingRpcMethod.Attributes attributes();

    @Nullable
    default JsonElement encodeParams(Params params) {
        return null;
    }

    @Nullable
    default Result decodeResult(JsonElement json) {
        return null;
    }

    static OutgoingRpcMethod.OutgoingRpcMethodBuilder<OutgoingRpcMethod.ParmeterlessNotification> notification() {
        return new OutgoingRpcMethod.OutgoingRpcMethodBuilder<>((methodInfo, attributes) -> {
            if (methodInfo.params().isPresent()) {
                throw new IllegalMethodDefinitionException("Method defined as not having parameters but is describing them");
            } else if (methodInfo.result().isPresent()) {
                throw new IllegalMethodDefinitionException("Method defined as not having result but is describing it");
            } else {
                return new OutgoingRpcMethod.ParmeterlessNotification(methodInfo, attributes);
            }
        });
    }

    static <Params> OutgoingRpcMethod.OutgoingRpcMethodBuilder<OutgoingRpcMethod.Notification<Params>> notification(Codec<Params> paramsCodec) {
        return new OutgoingRpcMethod.OutgoingRpcMethodBuilder<>((methodInfo, attributes) -> {
            if (methodInfo.params().isEmpty()) {
                throw new IllegalMethodDefinitionException("Method defined as having parameters without describing them");
            } else if (methodInfo.result().isPresent()) {
                throw new IllegalMethodDefinitionException("Method defined as not having result but is describing it");
            } else {
                return new OutgoingRpcMethod.Notification<>(methodInfo, attributes, paramsCodec);
            }
        });
    }

    static <Result> OutgoingRpcMethod.OutgoingRpcMethodBuilder<OutgoingRpcMethod.ParameterlessMethod<Result>> request(Codec<Result> resultCodec) {
        return new OutgoingRpcMethod.OutgoingRpcMethodBuilder<>((methodInfo, attributes) -> {
            if (methodInfo.params().isPresent()) {
                throw new IllegalMethodDefinitionException("Method defined as not having parameters but is describing them");
            } else if (methodInfo.result().isEmpty()) {
                throw new IllegalMethodDefinitionException("Method lacks result");
            } else {
                return new OutgoingRpcMethod.ParameterlessMethod<>(methodInfo, attributes, resultCodec);
            }
        });
    }

    static <Params, Result> OutgoingRpcMethod.OutgoingRpcMethodBuilder<OutgoingRpcMethod.Method<Params, Result>> request(
        Codec<Params> paramsCodec, Codec<Result> resultCodec
    ) {
        return new OutgoingRpcMethod.OutgoingRpcMethodBuilder<>((methodInfo, attributes) -> {
            if (methodInfo.params().isEmpty()) {
                throw new IllegalMethodDefinitionException("Method defined as having parameters without describing them");
            } else if (methodInfo.result().isEmpty()) {
                throw new IllegalMethodDefinitionException("Method lacks result");
            } else {
                return new OutgoingRpcMethod.Method<>(methodInfo, attributes, paramsCodec, resultCodec);
            }
        });
    }

    record Attributes(boolean discoverable) {
    }

    @FunctionalInterface
    interface Factory<T extends OutgoingRpcMethod<?, ?>> {
        T create(MethodInfo info, OutgoingRpcMethod.Attributes attributes);
    }

    record Method<Params, Result>(MethodInfo info, OutgoingRpcMethod.Attributes attributes, Codec<Params> paramsCodec, Codec<Result> resultCodec)
        implements OutgoingRpcMethod<Params, Result> {
        @Nullable
        @Override
        public JsonElement encodeParams(Params params) {
            return this.paramsCodec.encodeStart(JsonOps.INSTANCE, params).getOrThrow();
        }

        @Override
        public Result decodeResult(JsonElement json) {
            return this.resultCodec.parse(JsonOps.INSTANCE, json).getOrThrow();
        }
    }

    record Notification<Params>(MethodInfo info, OutgoingRpcMethod.Attributes attributes, Codec<Params> paramsCodec) implements OutgoingRpcMethod<Params, Void> {
        @Nullable
        @Override
        public JsonElement encodeParams(Params params) {
            return this.paramsCodec.encodeStart(JsonOps.INSTANCE, params).getOrThrow();
        }
    }

    class OutgoingRpcMethodBuilder<T extends OutgoingRpcMethod<?, ?>> {
        public static final OutgoingRpcMethod.Attributes DEFAULT_ATTRIBUTES = new OutgoingRpcMethod.Attributes(true);
        private final OutgoingRpcMethod.Factory<T> method;
        private String description = "";
        @Nullable
        private ParamInfo paramInfo;
        @Nullable
        private ResultInfo resultInfo;

        public OutgoingRpcMethodBuilder(OutgoingRpcMethod.Factory<T> method) {
            this.method = method;
        }

        public OutgoingRpcMethod.OutgoingRpcMethodBuilder<T> description(String description) {
            this.description = description;
            return this;
        }

        public OutgoingRpcMethod.OutgoingRpcMethodBuilder<T> response(ResultInfo resultInfo) {
            this.resultInfo = resultInfo;
            return this;
        }

        public OutgoingRpcMethod.OutgoingRpcMethodBuilder<T> param(ParamInfo paramInfo) {
            this.paramInfo = paramInfo;
            return this;
        }

        private T build() {
            MethodInfo methodInfo = new MethodInfo(this.description, this.paramInfo, this.resultInfo);
            return this.method.create(methodInfo, DEFAULT_ATTRIBUTES);
        }

        public Holder.Reference<T> register(String name) {
            return this.register(ResourceLocation.withDefaultNamespace("notification/" + name));
        }

        private Holder.Reference<T> register(ResourceLocation name) {
            return Registry.registerForHolder(BuiltInRegistries.OUTGOING_RPC_METHOD, name, this.build());
        }
    }

    record ParameterlessMethod<Result>(MethodInfo info, OutgoingRpcMethod.Attributes attributes, Codec<Result> resultCodec)
        implements OutgoingRpcMethod<Void, Result> {
        @Override
        public Result decodeResult(JsonElement json) {
            return this.resultCodec.parse(JsonOps.INSTANCE, json).getOrThrow();
        }
    }

    record ParmeterlessNotification(MethodInfo info, OutgoingRpcMethod.Attributes attributes) implements OutgoingRpcMethod<Void, Void> {
    }
}

