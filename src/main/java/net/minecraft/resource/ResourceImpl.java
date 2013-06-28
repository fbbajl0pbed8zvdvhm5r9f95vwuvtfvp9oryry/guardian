package net.minecraft.resource;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ResourceMetadataProvider;
import net.minecraft.util.Identifier;
import net.minecraft.util.MetadataSerializer;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class ResourceImpl implements Resource {
    private final Map metaProviders = Maps.newHashMap();
    private final Identifier id;
    private final InputStream inputStream;
    private final InputStream metaInputStream;
    private final MetadataSerializer metaSerializer;
    private boolean readMetadata;
    private JsonObject metadata;

    public ResourceImpl(Identifier var1, InputStream var2, InputStream var3, MetadataSerializer var4) {
        this.id = var1;
        this.inputStream = var2;
        this.metaInputStream = var3;
        this.metaSerializer = var4;
    }

    @Override
    public InputStream getInputStream() {
        return this.inputStream;
    }

    @Override
    public boolean hasMetadata() {
        return this.metaInputStream != null;
    }

    @Override
    public ResourceMetadataProvider getMetadata(String var1) {
        if (!this.hasMetadata()) {
            return null;
        }

        if (this.metadata == null && !this.readMetadata) {
            this.readMetadata = true;
            BufferedReader var2 = null;

            try {
                var2 = new BufferedReader(new InputStreamReader(this.metaInputStream));
                this.metadata = new JsonParser().parse(var2).getAsJsonObject();
            } finally {
                IOUtils.closeQuietly(var2);
            }
        }

        ResourceMetadataProvider var6 = (ResourceMetadataProvider)this.metaProviders.get(var1);
        if (var6 == null) {
            var6 = this.metaSerializer.fromJson(var1, this.metadata);
        }

        return var6;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 instanceof ResourceImpl) {
            ResourceImpl var2 = (ResourceImpl)var1;
            return this.id != null ? this.id.equals(var2.id) : var2.id == null;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.id == null ? 0 : this.id.hashCode();
    }
}

