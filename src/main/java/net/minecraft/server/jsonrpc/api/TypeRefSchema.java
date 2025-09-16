package net.minecraft.server.jsonrpc.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.net.URI;
import java.util.List;
import java.util.Optional;

public record TypeRefSchema(Optional<URI> reference, Optional<String> type, Optional<List<String>> enumValues) {
    public static final MapCodec<TypeRefSchema> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                ReferenceUtil.REFERENCE_CODEC.optionalFieldOf("$ref").forGetter(TypeRefSchema::reference),
                Codec.STRING.optionalFieldOf("type").forGetter(TypeRefSchema::type),
                Codec.STRING.listOf().optionalFieldOf("enum").forGetter(TypeRefSchema::enumValues)
            )
            .apply(instance, TypeRefSchema::new)
    );

    public static TypeRefSchema ofRef(URI uRI) {
        return new TypeRefSchema(Optional.of(uRI), Optional.empty(), Optional.empty());
    }

    public static TypeRefSchema ofType(String string) {
        return new TypeRefSchema(Optional.empty(), Optional.of(string), Optional.empty());
    }
}

