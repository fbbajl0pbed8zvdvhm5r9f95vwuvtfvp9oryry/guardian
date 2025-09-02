package net.minecraft.server.dedicated.management;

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
import net.minecraft.registry.Registries;
import net.minecraft.server.dedicated.management.schema.RpcItemSchema;
import net.minecraft.server.dedicated.management.schema.RpcSchema;

public class RpcDiscover {
    public static final String COMPONENTS_SCHEMAS = "#/components/schemas/";

    public static RpcDiscover.Document handleRpcDiscover(Map<String, RpcSchema> schemas) {
        List<RpcMethodInfo> list = new ArrayList<>(Registries.INCOMING_RPC_METHOD.size() + Registries.OUTGOING_RPC_METHOD.size());
        Set<String> set = new HashSet<>();

        for (IncomingRpcMethod incomingRpcMethod : Registries.INCOMING_RPC_METHOD) {
            if (incomingRpcMethod.methodInfo().discoverable()) {
                list.add(resolveMethodSchemas(incomingRpcMethod.methodInfo(), set));
            }
        }

        for (OutgoingRpcMethod<?, ?> outgoingRpcMethod : Registries.OUTGOING_RPC_METHOD) {
            if (outgoingRpcMethod.methodInfo().discoverable()) {
                list.add(resolveMethodSchemas(outgoingRpcMethod.methodInfo(), set));
            }
        }

        Map<String, RpcSchema> map = new HashMap<>();
        schemas.forEach((reference, schema) -> map.put(reference, resolveSchema(schema, ref -> "#/components/schemas/" + ref)));
        RpcDiscover.Info info = new RpcDiscover.Info("Minecraft Server JSON-RPC", "1.0.0");
        return new RpcDiscover.Document("1.3.2", info, list, new RpcDiscover.Components(map));
    }

    private static RpcMethodInfo resolveMethodSchemas(RpcMethodInfo methodInfo, Set<String> allReferences) {
        Optional<RpcResponseResult> optional = methodInfo.result();
        if (optional.isPresent()) {
            RpcResponseResult rpcResponseResult = optional.get();
            RpcSchema rpcSchema = resolveSchema(rpcResponseResult.schema(), ref -> {
                allReferences.add(ref);
                return "#/components/schemas/" + ref;
            });
            optional = Optional.of(new RpcResponseResult(rpcResponseResult.name(), rpcSchema));
        }

        List<RpcRequestParameter> list = new ArrayList<>();

        for (RpcRequestParameter rpcRequestParameter : methodInfo.params()) {
            RpcSchema rpcSchema2 = resolveSchema(rpcRequestParameter.schema(), ref -> {
                allReferences.add(ref);
                return "#/components/schemas/" + ref;
            });
            list.add(new RpcRequestParameter(rpcRequestParameter.name(), rpcSchema2, rpcRequestParameter.required()));
        }

        return new RpcMethodInfo(methodInfo.name(), methodInfo.description(), true, true, list, optional);
    }

    private static RpcSchema resolveSchema(RpcSchema schema, Function<String, String> referencePrefixAdder) {
        if (schema.reference().isPresent()) {
            return RpcSchema.ofReference(referencePrefixAdder.apply(schema.reference().get()));
        }

        if (schema.items().isPresent()) {
            return RpcSchema.ofArray(resolveItemSchema(schema.items().get(), referencePrefixAdder).toItemSchema());
        }

        if (!schema.properties().isPresent()) {
            return schema.type().isPresent() ? RpcSchema.ofLiteral(schema.type().get()) : RpcSchema.ofObject();
        }

        Map<String, RpcItemSchema> map = new HashMap<>();

        for (Entry<String, RpcItemSchema> entry : schema.properties().get().entrySet()) {
            map.put(entry.getKey(), resolveItemSchema(entry.getValue(), referencePrefixAdder).toItemSchema());
        }

        return RpcSchema.ofObjectWithProperties(map);
    }

    private static RpcSchema resolveItemSchema(RpcItemSchema itemSchema, Function<String, String> referencePrefixAdder) {
        if (itemSchema.reference().isPresent()) {
            return RpcSchema.ofReference(referencePrefixAdder.apply(itemSchema.reference().get()));
        } else if (itemSchema.items().isPresent() && itemSchema.items().get().reference().isPresent()) {
            return RpcSchema.ofArray(RpcItemSchema.ofReference(referencePrefixAdder.apply(itemSchema.items().get().reference().get())));
        } else if (itemSchema.items().isPresent() && itemSchema.items().get().type().isPresent()) {
            return itemSchema.items().get().enumValues().isPresent()
                ? RpcSchema.ofArray(RpcItemSchema.ofEnum(itemSchema.items().get().enumValues().get()))
                : RpcSchema.ofArray(RpcItemSchema.ofType(itemSchema.items().get().type().get()));
        } else if (itemSchema.enumValues().isPresent()) {
            return RpcSchema.ofList(itemSchema.enumValues().get());
        } else {
            return itemSchema.type().isPresent() ? RpcSchema.ofLiteral(itemSchema.type().get()) : RpcSchema.ofObject();
        }
    }

    public record Components(Map<String, RpcSchema> schemas) {
        public static final MapCodec<RpcDiscover.Components> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(Codec.unboundedMap(Codec.STRING, RpcSchema.CODEC.codec()).fieldOf("schemas").forGetter(RpcDiscover.Components::schemas))
                .apply(instance, RpcDiscover.Components::new)
        );
    }

    public record Document(String jsonRpcProtocolVersion, RpcDiscover.Info discoverInfo, List<RpcMethodInfo> methods, RpcDiscover.Components components) {
        public static final MapCodec<RpcDiscover.Document> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.fieldOf("openrpc").forGetter(RpcDiscover.Document::jsonRpcProtocolVersion),
                    RpcDiscover.Info.CODEC.codec().fieldOf("info").forGetter(RpcDiscover.Document::discoverInfo),
                    Codec.list(RpcMethodInfo.CODEC.codec()).fieldOf("methods").forGetter(RpcDiscover.Document::methods),
                    RpcDiscover.Components.CODEC.codec().fieldOf("components").forGetter(RpcDiscover.Document::components)
                )
                .apply(instance, RpcDiscover.Document::new)
        );
    }

    public record Info(String title, String version) {
        public static final MapCodec<RpcDiscover.Info> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.fieldOf("title").forGetter(RpcDiscover.Info::title), Codec.STRING.fieldOf("version").forGetter(RpcDiscover.Info::version)
                )
                .apply(instance, RpcDiscover.Info::new)
        );
    }
}

