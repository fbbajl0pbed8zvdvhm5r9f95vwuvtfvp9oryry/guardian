package net.minecraft.client.resource;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ResourcePackMetadata implements ResourceMetadataProvider {
    private final String field_6672;
    private final int format;

    public ResourcePackMetadata(String var1, int var2) {
        this.field_6672 = var1;
        this.format = var2;
    }

    public String method_5976() {
        return this.field_6672;
    }

    public int getPackFormat() {
        return this.format;
    }
}

