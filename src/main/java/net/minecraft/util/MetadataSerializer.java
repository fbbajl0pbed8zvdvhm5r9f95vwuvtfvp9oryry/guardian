package net.minecraft.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1983;
import net.minecraft.class_1988;
import net.minecraft.client.class_1673;
import net.minecraft.client.resource.ResourceMetadataProvider;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.registry.MutableRegistry;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class MetadataSerializer {
    private final Registry REGISTRY = new MutableRegistry();
    private final GsonBuilder GSON_BUILDER = new GsonBuilder();
    private Gson gson;

    public MetadataSerializer() {
        this.GSON_BUILDER.registerTypeHierarchyAdapter(Text.class, new class_1983());
        this.GSON_BUILDER.registerTypeHierarchyAdapter(Style.class, new class_1988());
        this.GSON_BUILDER.registerTypeAdapterFactory(new LowercaseEnumTypeAdapterFactory());
    }

    public void register(net.minecraft.client.resource.MetadataSerializer var1, Class var2) {
        this.REGISTRY.put(var1.getName(), new class_1673(this, var1, var2, null));
        this.GSON_BUILDER.registerTypeAdapter(var2, var1);
        this.gson = null;
    }

    public ResourceMetadataProvider fromJson(String var1, JsonObject var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("Metadata section name cannot be null");
        } else if (!var2.has(var1)) {
            return null;
        } else if (!var2.get(var1).isJsonObject()) {
            throw new IllegalArgumentException("Invalid metadata for '" + var1 + "' - expected object, found " + var2.get(var1));
        } else {
            class_1673 var3 = (class_1673)this.REGISTRY.get(var1);
            if (var3 == null) {
                throw new IllegalArgumentException("Don't know how to handle metadata section '" + var1 + "'");
            } else {
                return this.getGson().fromJson(var2.getAsJsonObject(var1), var3.field_6662);
            }
        }
    }

    private Gson getGson() {
        if (this.gson == null) {
            this.gson = this.GSON_BUILDER.create();
        }

        return this.gson;
    }
}

