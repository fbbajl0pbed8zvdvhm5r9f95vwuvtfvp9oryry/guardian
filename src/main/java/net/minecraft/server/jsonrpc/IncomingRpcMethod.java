package net.minecraft.server.jsonrpc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.jsonrpc.api.MethodInfo;
import net.minecraft.server.jsonrpc.api.ParamInfo;
import net.minecraft.server.jsonrpc.api.ResultInfo;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.jsonrpc.methods.EncodeJsonRpcException;
import net.minecraft.server.jsonrpc.methods.InvalidParameterJsonRpcException;

public interface IncomingRpcMethod {
    MethodInfo methodInfo();

    JsonElement apply(MinecraftApi minecraftApi, @Nullable JsonElement jsonElement, ClientInfo clientInfo);

    static <Result> IncomingRpcMethod.IncomingRpcMethodBuilder<IncomingRpcMethod.ParameterlessMethod<Result>> method(
        IncomingRpcMethod.ParameterlessRpcMethodFunction<Result> parameterlessRpcMethodFunction, Codec<Result> codec
    ) {
        return new IncomingRpcMethod.IncomingRpcMethodBuilder<>(
            methodInfo -> new IncomingRpcMethod.ParameterlessMethod<>(methodInfo, codec, parameterlessRpcMethodFunction)
        );
    }

    static <Params, Result> IncomingRpcMethod.IncomingRpcMethodBuilder<IncomingRpcMethod.Method<Params, Result>> method(
        IncomingRpcMethod.RpcMethodFunction<Params, Result> rpcMethodFunction, Codec<Params> codec, Codec<Result> codec2
    ) {
        return new IncomingRpcMethod.IncomingRpcMethodBuilder<>(methodInfo -> new IncomingRpcMethod.Method<>(methodInfo, codec, codec2, rpcMethodFunction));
    }

    static <Result> IncomingRpcMethod.IncomingRpcMethodBuilder<IncomingRpcMethod.ParameterlessMethod<Result>> method(
        Function<MinecraftApi, Result> function, Codec<Result> codec
    ) {
        return new IncomingRpcMethod.IncomingRpcMethodBuilder<>(
            methodInfo -> new IncomingRpcMethod.ParameterlessMethod<>(methodInfo, codec, (minecraftApi, clientInfo) -> function.apply(minecraftApi))
        );
    }

    class IncomingRpcMethodBuilder<T extends IncomingRpcMethod> {
        private final Function<MethodInfo, T> method;
        private String description = "";
        @Nullable
        private ParamInfo paramInfo;
        @Nullable
        private ResultInfo resultInfo;
        private boolean discoverable = true;
        private boolean runOnMainThread = true;

        public IncomingRpcMethodBuilder(Function<MethodInfo, T> function) {
            this.method = function;
        }

        public IncomingRpcMethod.IncomingRpcMethodBuilder<T> description(String string) {
            this.description = string;
            return this;
        }

        public IncomingRpcMethod.IncomingRpcMethodBuilder<T> response(ResultInfo resultInfo) {
            this.resultInfo = resultInfo;
            return this;
        }

        public IncomingRpcMethod.IncomingRpcMethodBuilder<T> param(ParamInfo paramInfo) {
            this.paramInfo = paramInfo;
            return this;
        }

        public IncomingRpcMethod.IncomingRpcMethodBuilder<T> undiscoverable() {
            this.discoverable = false;
            return this;
        }

        public IncomingRpcMethod.IncomingRpcMethodBuilder<T> notOnMainThread() {
            this.runOnMainThread = false;
            return this;
        }

        public T build(String string, String string2) {
            MethodInfo methodInfo = new MethodInfo(
                ResourceLocation.fromNamespaceAndPath(string, string2), this.description, this.runOnMainThread, this.discoverable
            );
            if (this.paramInfo != null) {
                methodInfo = methodInfo.withParam(this.paramInfo);
            }

            if (this.resultInfo != null) {
                methodInfo = methodInfo.withResult(this.resultInfo);
            }

            return this.method.apply(methodInfo);
        }

        public IncomingRpcMethod register(Registry<IncomingRpcMethod> registry, String string, String string2) {
            ResourceLocation resourceLocation = ResourceLocation.withDefaultNamespace(string2);
            return Registry.register(registry, resourceLocation, this.build(string, string2));
        }
    }

    record Method<Params, Result>(
        MethodInfo methodInfo, Codec<Params> paramsCodec, Codec<Result> resultCodec, IncomingRpcMethod.RpcMethodFunction<Params, Result> function
    ) implements IncomingRpcMethod {
        @Override
        public JsonElement apply(MinecraftApi minecraftApi, @Nullable JsonElement jsonElement, ClientInfo clientInfo) {
            if (jsonElement != null && jsonElement.isJsonArray()) {
                JsonArray jsonArray = jsonElement.getAsJsonArray();
                if (!jsonArray.isEmpty() && jsonArray.size() <= 1) {
                    Params object = this.paramsCodec.parse(JsonOps.INSTANCE, jsonArray.get(0)).getOrThrow(InvalidParameterJsonRpcException::new);
                    Result object2 = this.function.apply(minecraftApi, object, clientInfo);
                    return this.resultCodec.encodeStart(JsonOps.INSTANCE, object2).getOrThrow(EncodeJsonRpcException::new);
                } else {
                    throw new InvalidParameterJsonRpcException("Expected exactly one element in the params array");
                }
            } else {
                throw new InvalidParameterJsonRpcException("Expected params array with exactly one element");
            }
        }
    }

    record ParameterlessMethod<Result>(MethodInfo methodInfo, Codec<Result> resultCodec, IncomingRpcMethod.ParameterlessRpcMethodFunction<Result> supplier)
        implements IncomingRpcMethod {
        @Override
        public JsonElement apply(MinecraftApi minecraftApi, @Nullable JsonElement jsonElement, ClientInfo clientInfo) {
            if (jsonElement == null || jsonElement.isJsonArray() && jsonElement.getAsJsonArray().isEmpty()) {
                Result object = this.supplier.apply(minecraftApi, clientInfo);
                return this.resultCodec.encodeStart(JsonOps.INSTANCE, object).getOrThrow(InvalidParameterJsonRpcException::new);
            } else {
                throw new InvalidParameterJsonRpcException("Expected no params, or an empty array");
            }
        }
    }

    @FunctionalInterface
    interface ParameterlessRpcMethodFunction<Result> {
        Result apply(MinecraftApi minecraftApi, ClientInfo clientInfo);
    }

    @FunctionalInterface
    interface RpcMethodFunction<Params, Result> {
        Result apply(MinecraftApi minecraftApi, Params object, ClientInfo clientInfo);
    }
}

