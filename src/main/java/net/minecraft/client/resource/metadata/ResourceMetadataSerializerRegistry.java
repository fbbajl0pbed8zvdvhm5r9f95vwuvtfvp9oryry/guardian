package net.minecraft.client.resource.metadata;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.serializer.ResourceMetadataSerializer;
import net.minecraft.text.Style;
import net.minecraft.text.Style__Serializer;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;
import net.minecraft.util.LowercaseEnumTypeAdapterFactory;
import net.minecraft.util.registry.MappedRegistry;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class ResourceMetadataSerializerRegistry {
    private final Registry registry = new MappedRegistry();
    private final GsonBuilder gsonBuilder = new GsonBuilder();
    private Gson gson;

    public ResourceMetadataSerializerRegistry() {
        this.gsonBuilder.registerTypeHierarchyAdapter(Text.class, new Text__Serializer());
        this.gsonBuilder.registerTypeHierarchyAdapter(Style.class, new Style__Serializer());
        this.gsonBuilder.registerTypeAdapterFactory(new LowercaseEnumTypeAdapterFactory());
    }

    public void register(ResourceMetadataSerializer var1, Class var2) {
        this.registry.put(var1.getName(), new ResourceMetadataSerializerRegistry__Entry(this, var1, var2, null));
        this.gsonBuilder.registerTypeAdapter(var2, var1);
        this.gson = null;
    }

    public ResourceMetadataSection readMetadata(String var1, JsonObject var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("Metadata section name cannot be null");
        } else if (!var2.has(var1)) {
            return null;
        } else if (!var2.get(var1).isJsonObject()) {
            throw new IllegalArgumentException("Invalid metadata for '" + var1 + "' - expected object, found " + var2.get(var1));
        } else {
            ResourceMetadataSerializerRegistry__Entry var3 = (ResourceMetadataSerializerRegistry__Entry)this.registry.get(var1);
            if (var3 == null) {
                throw new IllegalArgumentException("Don't know how to handle metadata section '" + var1 + "'");
            } else {
                return this.getGson().fromJson(var2.getAsJsonObject(var1), var3.metadataType);
            }
        }
    }

    private Gson getGson() {
        if (this.gson == null) {
            this.gson = this.gsonBuilder.create();
        }

        return this.gson;
    }
}

