package net.minecraft.resource.metadata;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.resource.InputSupplier;
import net.minecraft.util.JsonHelper;

public interface ResourceMetadata {
    ResourceMetadata NONE = new ResourceMetadata() {
        @Override
        public <T> Optional<T> decode(ResourceMetadataSerializer<T> serializer) {
            return Optional.empty();
        }
    };
    InputSupplier<ResourceMetadata> NONE_SUPPLIER = () -> NONE;

    static ResourceMetadata create(InputStream stream) throws IOException {
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            final JsonObject jsonObject = JsonHelper.deserialize(bufferedReader);
            return new ResourceMetadata() {
                @Override
                public <T> Optional<T> decode(ResourceMetadataSerializer<T> serializer) {
                    String string = serializer.name();
                    if (jsonObject.has(string)) {
                        T object = serializer.codec().parse(JsonOps.INSTANCE, jsonObject.get(string)).getOrThrow(JsonParseException::new);
                        return Optional.of(object);
                    } else {
                        return Optional.empty();
                    }
                }
            };
        }
    }

    <T> Optional<T> decode(ResourceMetadataSerializer<T> serializer);

    default <T> Optional<ResourceMetadataSerializer.Value<T>> method_72365(ResourceMetadataSerializer<T> additionalMetadata) {
        return this.decode(additionalMetadata).map(additionalMetadata::value);
    }

    default List<ResourceMetadataSerializer.Value<?>> method_72364(Collection<ResourceMetadataSerializer<?>> collection) {
        return collection.stream().map(this::method_72365).flatMap(Optional::stream).collect(Collectors.toUnmodifiableList());
    }
}

