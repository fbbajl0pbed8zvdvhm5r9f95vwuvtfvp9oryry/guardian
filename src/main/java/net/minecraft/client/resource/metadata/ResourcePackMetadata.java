package net.minecraft.client.resource.metadata;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ResourcePackMetadata implements ResourceMetadataSection {
    private final String description;
    private final int format;

    public ResourcePackMetadata(String var1, int var2) {
        this.description = var1;
        this.format = var2;
    }

    public String getDescription() {
        return this.description;
    }

    public int getFormat() {
        return this.format;
    }
}

