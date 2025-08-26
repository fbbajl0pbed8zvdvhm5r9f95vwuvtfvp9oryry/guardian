package net.minecraft.server.jsonrpc;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.jsonrpc.api.MethodInfo;
import net.minecraft.server.jsonrpc.api.ParamInfo;
import net.minecraft.server.jsonrpc.api.ResultInfo;

public interface OutgoingRpcMethod<Params, Result> {
    MethodInfo methodInfo();

    @Nullable
    default JsonElement encodeParams(Params object) {
        return null;
    }

    @Nullable
    default Result decodeResult(JsonElement jsonElement) {
        return null;
    }

    static OutgoingRpcMethod.OutgoingRpcMethodBuilder<OutgoingRpcMethod.ParmeterlessNotification> notification() {
        return new OutgoingRpcMethod.OutgoingRpcMethodBuilder<>(OutgoingRpcMethod.ParmeterlessNotification::new);
    }

    static <Params> OutgoingRpcMethod.OutgoingRpcMethodBuilder<OutgoingRpcMethod.Notification<Params>> notification(Codec<Params> codec) {
        return new OutgoingRpcMethod.OutgoingRpcMethodBuilder<>(methodInfo -> new OutgoingRpcMethod.Notification<>(methodInfo, codec));
    }

    static <Result> OutgoingRpcMethod.OutgoingRpcMethodBuilder<OutgoingRpcMethod.ParameterlessMethod<Result>> request(Codec<Result> codec) {
        return new OutgoingRpcMethod.OutgoingRpcMethodBuilder<>(methodInfo -> new OutgoingRpcMethod.ParameterlessMethod<>(methodInfo, codec));
    }

    static <Params, Result> OutgoingRpcMethod.OutgoingRpcMethodBuilder<OutgoingRpcMethod.Method<Params, Result>> request(
        Codec<Params> codec, Codec<Result> codec2
    ) {
        return new OutgoingRpcMethod.OutgoingRpcMethodBuilder<>(methodInfo -> new OutgoingRpcMethod.Method<>(methodInfo, codec, codec2));
    }

    record Method<Params, Result>(MethodInfo methodInfo, Codec<Params> paramsCodec, Codec<Result> resultCodec) implements OutgoingRpcMethod<Params, Result> {
        @Nullable
        @Override
        public JsonElement encodeParams(Params object) {
            return this.paramsCodec.encodeStart(JsonOps.INSTANCE, object).getOrThrow();
        }

        @Override
        public Result decodeResult(JsonElement jsonElement) {
            return this.resultCodec.parse(JsonOps.INSTANCE, jsonElement).getOrThrow();
        }
    }

    record Notification<Params>(MethodInfo methodInfo, Codec<Params> paramsCodec) implements OutgoingRpcMethod<Params, Void> {
        @Nullable
        @Override
        public JsonElement encodeParams(Params object) {
            return this.paramsCodec.encodeStart(JsonOps.INSTANCE, object).getOrThrow();
        }
    }

    class OutgoingRpcMethodBuilder<T extends OutgoingRpcMethod<?, ?>> {
        private final Function<MethodInfo, T> method;
        private String description = "";
        @Nullable
        private ParamInfo paramInfo;
        @Nullable
        private ResultInfo resultInfo;

        public OutgoingRpcMethodBuilder(Function<MethodInfo, T> function) {
            this.method = function;
        }

        public OutgoingRpcMethod.OutgoingRpcMethodBuilder<T> description(String string) {
            this.description = string;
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

        private T build(String string, String string2) {
            MethodInfo methodInfo = new MethodInfo(ResourceLocation.fromNamespaceAndPath(string, string2), this.description, true, true);
            if (this.paramInfo != null) {
                methodInfo = methodInfo.withParam(this.paramInfo);
            }

            if (this.resultInfo != null) {
                methodInfo = methodInfo.withResult(this.resultInfo);
            }

            return this.method.apply(methodInfo);
        }

        public T register(String string, String string2) {
            ResourceLocation resourceLocation = ResourceLocation.fromNamespaceAndPath(string, string2);
            return Registry.register(BuiltInRegistries.OUTGOING_RPC_METHOD, resourceLocation, this.build(string, string2));
        }
    }

    record ParameterlessMethod<Result>(MethodInfo methodInfo, Codec<Result> resultCodec) implements OutgoingRpcMethod<Void, Result> {
        @Override
        public Result decodeResult(JsonElement jsonElement) {
            return this.resultCodec.parse(JsonOps.INSTANCE, jsonElement).getOrThrow();
        }
    }

    record ParmeterlessNotification(MethodInfo methodInfo) implements OutgoingRpcMethod<Void, Void> {
    }
}

