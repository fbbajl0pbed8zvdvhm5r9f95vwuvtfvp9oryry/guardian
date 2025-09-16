package net.minecraft.server.jsonrpc.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.net.URI;
import java.util.List;
import java.util.Optional;

public record FlatSchema(Optional<URI> reference, Optional<String> type, Optional<TypeRefSchema> items, Optional<List<String>> enumValues) {
    public static final MapCodec<FlatSchema> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                ReferenceUtil.REFERENCE_CODEC.optionalFieldOf("$ref").forGetter(FlatSchema::reference),
                Codec.STRING.optionalFieldOf("type").forGetter(FlatSchema::type),
                TypeRefSchema.CODEC.codec().optionalFieldOf("items").forGetter(FlatSchema::items),
                Codec.STRING.listOf().optionalFieldOf("enum").forGetter(FlatSchema::enumValues)
            )
            .apply(instance, FlatSchema::new)
    );

    public static FlatSchema ofRef(URI uRI) {
        return new FlatSchema(Optional.of(uRI), Optional.empty(), Optional.empty(), Optional.empty());
    }

    public static FlatSchema ofType(String string) {
        return new FlatSchema(Optional.empty(), Optional.of(string), Optional.empty(), Optional.empty());
    }

    public static FlatSchema ofEnum(List<String> list) {
        return new FlatSchema(Optional.empty(), Optional.of("string"), Optional.empty(), Optional.of(list));
    }

    public static FlatSchema arrayOf(TypeRefSchema typeRefSchema) {
        return new FlatSchema(Optional.empty(), Optional.of("array"), Optional.of(typeRefSchema), Optional.empty());
    }

    public FlatSchema asArray() {
        return new FlatSchema(
            Optional.empty(), Optional.of("array"), Optional.of(new TypeRefSchema(Optional.empty(), this.type, this.enumValues)), Optional.empty()
        );
    }
}

