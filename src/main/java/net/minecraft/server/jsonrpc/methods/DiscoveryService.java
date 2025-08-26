package net.minecraft.server.jsonrpc.methods;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.jsonrpc.IncomingRpcMethod;
import net.minecraft.server.jsonrpc.OutgoingRpcMethod;
import net.minecraft.server.jsonrpc.api.FlatSchema;
import net.minecraft.server.jsonrpc.api.MethodInfo;
import net.minecraft.server.jsonrpc.api.ParamInfo;
import net.minecraft.server.jsonrpc.api.ResultInfo;
import net.minecraft.server.jsonrpc.api.Schema;

public class DiscoveryService {
    public static final String COMPONENTS_SCHEMAS = "#/components/schemas/";

    public static DiscoveryService.DiscoverResponse discover(Map<String, Schema> map) {
        List<MethodInfo> list = new ArrayList<>(BuiltInRegistries.INCOMING_RPC_METHOD.size() + BuiltInRegistries.OUTGOING_RPC_METHOD.size());
        Set<String> set = new HashSet<>();

        for (IncomingRpcMethod incomingRpcMethod : BuiltInRegistries.INCOMING_RPC_METHOD) {
            if (incomingRpcMethod.methodInfo().discoverable()) {
                list.add(createMethodInfo(incomingRpcMethod.methodInfo(), set));
            }
        }

        for (OutgoingRpcMethod<?, ?> outgoingRpcMethod : BuiltInRegistries.OUTGOING_RPC_METHOD) {
            if (outgoingRpcMethod.methodInfo().discoverable()) {
                list.add(createMethodInfo(outgoingRpcMethod.methodInfo(), set));
            }
        }

        Map<String, Schema> map2 = new HashMap<>();
        map.forEach((string, schema) -> map2.put(string, replaceRefsInSchema(schema, stringx -> "#/components/schemas/" + stringx)));
        DiscoveryService.DiscoverInfo discoverInfo = new DiscoveryService.DiscoverInfo("Minecraft Server JSON-RPC", "1.0.0");
        return new DiscoveryService.DiscoverResponse("1.3.2", discoverInfo, list, new DiscoveryService.DiscoverComponents(map2));
    }

    private static MethodInfo createMethodInfo(MethodInfo methodInfo, Set<String> set) {
        Optional<ResultInfo> optional = methodInfo.result();
        if (optional.isPresent()) {
            ResultInfo resultInfo = optional.get();
            Schema schema = replaceRefsInSchema(resultInfo.schema(), string -> {
                set.add(string);
                return "#/components/schemas/" + string;
            });
            optional = Optional.of(new ResultInfo(resultInfo.name(), schema));
        }

        List<ParamInfo> list = new ArrayList<>();

        for (ParamInfo paramInfo : methodInfo.params()) {
            Schema schema2 = replaceRefsInSchema(paramInfo.schema(), string -> {
                set.add(string);
                return "#/components/schemas/" + string;
            });
            list.add(new ParamInfo(paramInfo.name(), schema2, paramInfo.required()));
        }

        return new MethodInfo(methodInfo.name(), methodInfo.description(), true, true, list, optional);
    }

    private static Schema replaceRefsInSchema(Schema schema, Function<String, String> function) {
        if (schema.reference().isPresent()) {
            return Schema.ofRef(function.apply(schema.reference().get()));
        }

        if (schema.items().isPresent()) {
            return Schema.arrayOf(replaceRefsInSchema(schema.items().get(), function).flatten());
        }

        if (!schema.properties().isPresent()) {
            return schema.type().isPresent() ? Schema.ofType(schema.type().get()) : Schema.record();
        }

        Map<String, FlatSchema> map = new HashMap<>();

        for (Entry<String, FlatSchema> entry : schema.properties().get().entrySet()) {
            map.put(entry.getKey(), replaceRefsInSchema(entry.getValue(), function).flatten());
        }

        return Schema.record(map);
    }

    private static Schema replaceRefsInSchema(FlatSchema flatSchema, Function<String, String> function) {
        if (flatSchema.reference().isPresent()) {
            return Schema.ofRef(function.apply(flatSchema.reference().get()));
        } else if (flatSchema.items().isPresent() && flatSchema.items().get().reference().isPresent()) {
            return Schema.arrayOf(FlatSchema.ofRef(function.apply(flatSchema.items().get().reference().get())));
        } else if (flatSchema.items().isPresent() && flatSchema.items().get().type().isPresent()) {
            return flatSchema.items().get().enumValues().isPresent()
                ? Schema.arrayOf(FlatSchema.ofEnum(flatSchema.items().get().enumValues().get()))
                : Schema.arrayOf(FlatSchema.ofType(flatSchema.items().get().type().get()));
        } else if (flatSchema.enumValues().isPresent()) {
            return Schema.ofEnum(flatSchema.enumValues().get());
        } else {
            return flatSchema.type().isPresent() ? Schema.ofType(flatSchema.type().get()) : Schema.record();
        }
    }

    public record DiscoverComponents(Map<String, Schema> schemas) {
        public static final MapCodec<DiscoveryService.DiscoverComponents> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.unboundedMap(Codec.STRING, Schema.CODEC.codec()).fieldOf("schemas").forGetter(DiscoveryService.DiscoverComponents::schemas)
                )
                .apply(instance, DiscoveryService.DiscoverComponents::new)
        );
    }

    public record DiscoverInfo(String title, String version) {
        public static final MapCodec<DiscoveryService.DiscoverInfo> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.fieldOf("title").forGetter(DiscoveryService.DiscoverInfo::title),
                    Codec.STRING.fieldOf("version").forGetter(DiscoveryService.DiscoverInfo::version)
                )
                .apply(instance, DiscoveryService.DiscoverInfo::new)
        );
    }

    public record DiscoverResponse(
        String jsonRpcProtocolVersion, DiscoveryService.DiscoverInfo discoverInfo, List<MethodInfo> methods, DiscoveryService.DiscoverComponents components
    ) {
        public static final MapCodec<DiscoveryService.DiscoverResponse> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.fieldOf("openrpc").forGetter(DiscoveryService.DiscoverResponse::jsonRpcProtocolVersion),
                    DiscoveryService.DiscoverInfo.CODEC.codec().fieldOf("info").forGetter(DiscoveryService.DiscoverResponse::discoverInfo),
                    Codec.list(MethodInfo.CODEC.codec()).fieldOf("methods").forGetter(DiscoveryService.DiscoverResponse::methods),
                    DiscoveryService.DiscoverComponents.CODEC.codec().fieldOf("components").forGetter(DiscoveryService.DiscoverResponse::components)
                )
                .apply(instance, DiscoveryService.DiscoverResponse::new)
        );
    }
}

