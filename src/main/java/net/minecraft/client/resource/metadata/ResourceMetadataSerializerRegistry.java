package net.minecraft.client.resource.metadata;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.serializer.ResourceMetadataSerializer;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.LowercaseEnumTypeAdapterFactory;
import net.minecraft.util.registry.MappedRegistry;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class ResourceMetadataSerializerRegistry {
    private final Registry<String, ResourceMetadataSerializerRegistry.Entry<? extends ResourceMetadataSection>> registry = new MappedRegistry<>();
    private final GsonBuilder gsonBuilder = new GsonBuilder();
    private Gson gson;

    public ResourceMetadataSerializerRegistry() {
        this.gsonBuilder.registerTypeHierarchyAdapter(Text.class, new Text.Serializer());
        this.gsonBuilder.registerTypeHierarchyAdapter(Style.class, new Style.Serializer());
        this.gsonBuilder.registerTypeAdapterFactory(new LowercaseEnumTypeAdapterFactory());
    }

    public <T extends ResourceMetadataSection> void register(ResourceMetadataSerializer<T> resourceMetadataSerializer, Class<T> class_) {
        this.registry.put(resourceMetadataSerializer.getName(), new ResourceMetadataSerializerRegistry.Entry<>(resourceMetadataSerializer, class_));
        this.gsonBuilder.registerTypeAdapter(class_, resourceMetadataSerializer);
        this.gson = null;
    }

    public <T extends ResourceMetadataSection> T readMetadata(String string, JsonObject jsonObject) {
        if (string == null) {
            throw new IllegalArgumentException("Metadata section name cannot be null");
        } else if (!jsonObject.has(string)) {
            return null;
        } else if (!jsonObject.get(string).isJsonObject()) {
            throw new IllegalArgumentException("Invalid metadata for '" + string + "' - expected object, found " + jsonObject.get(string));
        } else {
            ResourceMetadataSerializerRegistry.Entry<?> entry = this.registry.get(string);
            if (entry == null) {
                throw new IllegalArgumentException("Don't know how to handle metadata section '" + string + "'");
            } else {
                return this.getGson().fromJson(jsonObject.getAsJsonObject(string), entry.metadataType);
            }
        }
    }

    private Gson getGson() {
        if (this.gson == null) {
            this.gson = this.gsonBuilder.create();
        }

        return this.gson;
    }

    @Environment(EnvType.CLIENT)
    class Entry<T extends ResourceMetadataSection> {
        final ResourceMetadataSerializer<T> metadataSerializer;
        final Class<T> metadataType;

        private Entry(ResourceMetadataSerializer<T> resourceMetadataSerializer, Class<T> class_) {
            this.metadataSerializer = resourceMetadataSerializer;
            this.metadataType = class_;
        }
    }
}

