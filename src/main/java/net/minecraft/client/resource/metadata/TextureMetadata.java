package net.minecraft.client.resource.metadata;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TextureMetadata implements ResourceMetadataSection {
    private final boolean blur;
    private final boolean clamp;

    public TextureMetadata(boolean var1, boolean var2) {
        this.blur = var1;
        this.clamp = var2;
    }

    public boolean hasBlur() {
        return this.blur;
    }

    public boolean isClamped() {
        return this.clamp;
    }
}

