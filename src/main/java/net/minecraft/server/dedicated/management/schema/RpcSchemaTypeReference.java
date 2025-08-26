package net.minecraft.server.dedicated.management.schema;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;

public record RpcSchemaTypeReference(Optional<String> reference, Optional<String> type, Optional<List<String>> enumValues) {
    public static final MapCodec<RpcSchemaTypeReference> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.STRING.optionalFieldOf("$ref").forGetter(RpcSchemaTypeReference::reference),
                Codec.STRING.optionalFieldOf("type").forGetter(RpcSchemaTypeReference::type),
                Codec.STRING.listOf().optionalFieldOf("enum").forGetter(RpcSchemaTypeReference::enumValues)
            )
            .apply(instance, RpcSchemaTypeReference::new)
    );

    public static RpcSchemaTypeReference ofReference(String reference) {
        return new RpcSchemaTypeReference(Optional.of(reference), Optional.empty(), Optional.empty());
    }

    public static RpcSchemaTypeReference ofType(String type) {
        return new RpcSchemaTypeReference(Optional.empty(), Optional.of(type), Optional.empty());
    }
}

