package net.minecraft.client.resource;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ResourcePackMetadata implements ResourceMetadataProvider {
    private final String field_8133;
    private final int format;

    public ResourcePackMetadata(String var1, int var2) {
        this.field_8133 = var1;
        this.format = var2;
    }

    public String method_5976() {
        return this.field_8133;
    }

    public int getPackFormat() {
        return this.format;
    }
}

