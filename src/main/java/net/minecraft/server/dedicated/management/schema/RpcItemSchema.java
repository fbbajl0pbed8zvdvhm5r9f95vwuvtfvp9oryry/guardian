package net.minecraft.server.dedicated.management.schema;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.dedicated.management.UriUtil;

public record RpcItemSchema(Optional<URI> reference, Optional<String> type, Optional<RpcSchemaTypeReference> items, Optional<List<String>> enumValues) {
    public static final MapCodec<RpcItemSchema> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                UriUtil.URI_CODEC.optionalFieldOf("$ref").forGetter(RpcItemSchema::reference),
                Codec.STRING.optionalFieldOf("type").forGetter(RpcItemSchema::type),
                RpcSchemaTypeReference.CODEC.codec().optionalFieldOf("items").forGetter(RpcItemSchema::items),
                Codec.STRING.listOf().optionalFieldOf("enum").forGetter(RpcItemSchema::enumValues)
            )
            .apply(instance, RpcItemSchema::new)
    );

    public static RpcItemSchema ofReference(URI reference) {
        return new RpcItemSchema(Optional.of(reference), Optional.empty(), Optional.empty(), Optional.empty());
    }

    public static RpcItemSchema ofType(String type) {
        return new RpcItemSchema(Optional.empty(), Optional.of(type), Optional.empty(), Optional.empty());
    }

    public static RpcItemSchema ofEnum(List<String> enumValues) {
        return new RpcItemSchema(Optional.empty(), Optional.of("string"), Optional.empty(), Optional.of(enumValues));
    }

    public static RpcItemSchema ofArray(RpcSchemaTypeReference items) {
        return new RpcItemSchema(Optional.empty(), Optional.of("array"), Optional.of(items), Optional.empty());
    }

    public RpcItemSchema asArray() {
        return new RpcItemSchema(
            Optional.empty(), Optional.of("array"), Optional.of(new RpcSchemaTypeReference(Optional.empty(), this.type, this.enumValues)), Optional.empty()
        );
    }
}

