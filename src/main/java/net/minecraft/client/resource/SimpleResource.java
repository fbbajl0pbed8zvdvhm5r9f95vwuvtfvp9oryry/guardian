package net.minecraft.client.resource;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class SimpleResource implements Resource {
    private final Map metadataProviders = Maps.newHashMap();
    private final Identifier location;
    private final InputStream resource;
    private final InputStream metadata;
    private final ResourceMetadataSerializerRegistry metadataSerializers;
    private boolean hasReadMetadata;
    private JsonObject metadataJson;

    public SimpleResource(Identifier var1, InputStream var2, InputStream var3, ResourceMetadataSerializerRegistry var4) {
        this.location = var1;
        this.resource = var2;
        this.metadata = var3;
        this.metadataSerializers = var4;
    }

    @Override
    public Identifier getLocation() {
        return this.location;
    }

    @Override
    public InputStream asStream() {
        return this.resource;
    }

    @Override
    public boolean hasMetadata() {
        return this.metadata != null;
    }

    @Override
    public ResourceMetadataSection getMetadata(String var1) {
        if (!this.hasMetadata()) {
            return null;
        }

        if (this.metadataJson == null && !this.hasReadMetadata) {
            this.hasReadMetadata = true;
            BufferedReader var2 = null;

            try {
                var2 = new BufferedReader(new InputStreamReader(this.metadata));
                this.metadataJson = new JsonParser().parse(var2).getAsJsonObject();
            } finally {
                IOUtils.closeQuietly(var2);
            }
        }

        ResourceMetadataSection var6 = (ResourceMetadataSection)this.metadataProviders.get(var1);
        if (var6 == null) {
            var6 = this.metadataSerializers.readMetadata(var1, this.metadataJson);
        }

        return var6;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 instanceof SimpleResource) {
            SimpleResource var2 = (SimpleResource)var1;
            return this.location != null ? this.location.equals(var2.location) : var2.location == null;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.location == null ? 0 : this.location.hashCode();
    }
}

