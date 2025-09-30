package net.minecraft.server.jsonrpc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.Locale;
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
import net.minecraft.server.jsonrpc.methods.IllegalMethodDefinitionException;
import net.minecraft.server.jsonrpc.methods.InvalidParameterJsonRpcException;

public interface IncomingRpcMethod {
    MethodInfo info();

    IncomingRpcMethod.Attributes attributes();

    JsonElement apply(MinecraftApi api, @Nullable JsonElement json, ClientInfo clientInfo);

    static <Result> IncomingRpcMethod.IncomingRpcMethodBuilder<IncomingRpcMethod.ParameterlessMethod<Result>> method(
        IncomingRpcMethod.ParameterlessRpcMethodFunction<Result> supplier, Codec<Result> resultCodec
    ) {
        return new IncomingRpcMethod.IncomingRpcMethodBuilder<>((methodInfo, attributes) -> {
            if (methodInfo.params().isPresent()) {
                throw new IllegalMethodDefinitionException("Method defined as not having parameters but is describing them");
            } else if (methodInfo.result().isEmpty()) {
                throw new IllegalMethodDefinitionException("Method lacks result");
            } else {
                return new IncomingRpcMethod.ParameterlessMethod<>(methodInfo, attributes, resultCodec, supplier);
            }
        });
    }

    static <Params, Result> IncomingRpcMethod.IncomingRpcMethodBuilder<IncomingRpcMethod.Method<Params, Result>> method(
        IncomingRpcMethod.RpcMethodFunction<Params, Result> supplier, Codec<Params> paramsCodec, Codec<Result> resultCodec
    ) {
        return new IncomingRpcMethod.IncomingRpcMethodBuilder<>((methodInfo, attributes) -> {
            if (methodInfo.params().isEmpty()) {
                throw new IllegalMethodDefinitionException("Method defined as having parameters without describing them");
            } else if (methodInfo.result().isEmpty()) {
                throw new IllegalMethodDefinitionException("Method lacks result");
            } else {
                return new IncomingRpcMethod.Method<>(methodInfo, attributes, paramsCodec, resultCodec, supplier);
            }
        });
    }

    static <Result> IncomingRpcMethod.IncomingRpcMethodBuilder<IncomingRpcMethod.ParameterlessMethod<Result>> method(
        Function<MinecraftApi, Result> supplier, Codec<Result> resultCodec
    ) {
        return new IncomingRpcMethod.IncomingRpcMethodBuilder<>(
            (methodInfo, attributes) -> {
                if (methodInfo.params().isPresent()) {
                    throw new IllegalMethodDefinitionException("Method defined as not having parameters but is describing them");
                } else if (methodInfo.result().isEmpty()) {
                    throw new IllegalMethodDefinitionException("Method lacks result");
                } else {
                    return new IncomingRpcMethod.ParameterlessMethod<>(
                        methodInfo, attributes, resultCodec, (minecraftApi, clientInfo) -> supplier.apply(minecraftApi)
                    );
                }
            }
        );
    }

    record Attributes(boolean runOnMainThread, boolean discoverable) {
    }

    @FunctionalInterface
    interface Factory<T extends IncomingRpcMethod> {
        T create(MethodInfo info, IncomingRpcMethod.Attributes attributes);
    }

    class IncomingRpcMethodBuilder<T extends IncomingRpcMethod> {
        private final IncomingRpcMethod.Factory<T> method;
        private String description = "";
        @Nullable
        private ParamInfo paramInfo;
        @Nullable
        private ResultInfo resultInfo;
        private boolean discoverable = true;
        private boolean runOnMainThread = true;

        public IncomingRpcMethodBuilder(IncomingRpcMethod.Factory<T> method) {
            this.method = method;
        }

        public IncomingRpcMethod.IncomingRpcMethodBuilder<T> description(String description) {
            this.description = description;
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

        public T build() {
            MethodInfo methodInfo = new MethodInfo(this.description, this.paramInfo, this.resultInfo);
            return this.method.create(methodInfo, new IncomingRpcMethod.Attributes(this.runOnMainThread, this.discoverable));
        }

        public T register(Registry<IncomingRpcMethod> registry, String name) {
            return this.register(registry, ResourceLocation.withDefaultNamespace(name));
        }

        private T register(Registry<IncomingRpcMethod> registry, ResourceLocation name) {
            return Registry.register(registry, name, this.build());
        }
    }

    record Method<Params, Result>(
        MethodInfo info,
        IncomingRpcMethod.Attributes attributes,
        Codec<Params> paramsCodec,
        Codec<Result> resultCodec,
        IncomingRpcMethod.RpcMethodFunction<Params, Result> function
    ) implements IncomingRpcMethod {
        @Override
        public JsonElement apply(MinecraftApi api, @Nullable JsonElement json, ClientInfo clientInfo) {
            if (json != null && (json.isJsonArray() || json.isJsonObject())) {
                if (this.info.params().isEmpty()) {
                    throw new IllegalArgumentException("Method defined as having parameters without describing them");
                }

                JsonElement jsonElement2;
                if (json.isJsonObject()) {
                    String string = this.info.params().get().name();
                    JsonElement jsonElement = json.getAsJsonObject().get(string);
                    if (jsonElement == null) {
                        throw new InvalidParameterJsonRpcException(
                            String.format(Locale.ROOT, "Params passed by-name, but expected param [%s] does not exist", string)
                        );
                    }

                    jsonElement2 = jsonElement;
                } else {
                    JsonArray jsonArray = json.getAsJsonArray();
                    if (jsonArray.isEmpty() || jsonArray.size() > 1) {
                        throw new InvalidParameterJsonRpcException("Expected exactly one element in the params array");
                    }

                    jsonElement2 = jsonArray.get(0);
                }

                Params object = this.paramsCodec.parse(JsonOps.INSTANCE, jsonElement2).getOrThrow(InvalidParameterJsonRpcException::new);
                Result object2 = this.function.apply(api, object, clientInfo);
                return this.resultCodec.encodeStart(JsonOps.INSTANCE, object2).getOrThrow(EncodeJsonRpcException::new);
            } else {
                throw new InvalidParameterJsonRpcException("Expected params as array or named");
            }
        }
    }

    record ParameterlessMethod<Result>(
        MethodInfo info, IncomingRpcMethod.Attributes attributes, Codec<Result> resultCodec, IncomingRpcMethod.ParameterlessRpcMethodFunction<Result> supplier
    ) implements IncomingRpcMethod {
        @Override
        public JsonElement apply(MinecraftApi api, @Nullable JsonElement json, ClientInfo clientInfo) {
            if (json == null || json.isJsonArray() && json.getAsJsonArray().isEmpty()) {
                if (this.info.params().isPresent()) {
                    throw new IllegalArgumentException("Method defined as not having parameters but is describing them");
                }

                Result object = this.supplier.apply(api, clientInfo);
                return this.resultCodec.encodeStart(JsonOps.INSTANCE, object).getOrThrow(InvalidParameterJsonRpcException::new);
            } else {
                throw new InvalidParameterJsonRpcException("Expected no params, or an empty array");
            }
        }
    }

    @FunctionalInterface
    interface ParameterlessRpcMethodFunction<Result> {
        Result apply(MinecraftApi api, ClientInfo clientInfo);
    }

    @FunctionalInterface
    interface RpcMethodFunction<Params, Result> {
        Result apply(MinecraftApi api, Params params, ClientInfo clientInfo);
    }
}

