package net.minecraft.server.packs.resources;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Iterator;
import java.util.Optional;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.util.GsonHelper;

public interface ResourceMetadata {
    ResourceMetadata EMPTY = new ResourceMetadata() {
        public <T> Optional<T> getSection(MetadataSectionSerializer<T> metadataSectionSerializer) {
            return Optional.empty();
        }
    };
    IoSupplier<ResourceMetadata> EMPTY_SUPPLIER = () -> {
        return EMPTY;
    };

    static ResourceMetadata fromJsonStream(InputStream inputStream) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));

        ResourceMetadata var3;
        try {
            final JsonObject jsonObject = GsonHelper.parse((Reader)bufferedReader);
            var3 = new ResourceMetadata() {
                public <T> Optional<T> getSection(MetadataSectionSerializer<T> metadataSectionSerializer) {
                    String string = metadataSectionSerializer.getMetadataSectionName();
                    return jsonObject.has(string) ? Optional.of(metadataSectionSerializer.fromJson(GsonHelper.getAsJsonObject(jsonObject, string))) : Optional.empty();
                }
            };
        } catch (Throwable var5) {
            try {
                bufferedReader.close();
            } catch (Throwable var4) {
                var5.addSuppressed(var4);
            }

            throw var5;
        }

        bufferedReader.close();
        return var3;
    }

    <T> Optional<T> getSection(MetadataSectionSerializer<T> var1);

    default ResourceMetadata copySections(Collection<MetadataSectionSerializer<?>> collection) {
        Builder builder = new Builder();
        Iterator var3 = collection.iterator();

        while(var3.hasNext()) {
            MetadataSectionSerializer<?> metadataSectionSerializer = (MetadataSectionSerializer)var3.next();
            this.copySection(builder, metadataSectionSerializer);
        }

        return builder.build();
    }

    private <T> void copySection(Builder builder, MetadataSectionSerializer<T> metadataSectionSerializer) {
        this.getSection(metadataSectionSerializer).ifPresent((object) -> {
            builder.put(metadataSectionSerializer, object);
        });
    }

    public static class Builder {
        private final ImmutableMap.Builder<MetadataSectionSerializer<?>, Object> map = ImmutableMap.builder();

        public <T> Builder put(MetadataSectionSerializer<T> metadataSectionSerializer, T object) {
            this.map.put(metadataSectionSerializer, object);
            return this;
        }

        public ResourceMetadata build() {
            final ImmutableMap<MetadataSectionSerializer<?>, Object> immutableMap = this.map.build();
            return immutableMap.isEmpty() ? ResourceMetadata.EMPTY : new ResourceMetadata() {
                public <T> Optional<T> getSection(MetadataSectionSerializer<T> metadataSectionSerializer) {
                    return Optional.ofNullable(immutableMap.get(metadataSectionSerializer));
                }
            };
        }
    }
}

