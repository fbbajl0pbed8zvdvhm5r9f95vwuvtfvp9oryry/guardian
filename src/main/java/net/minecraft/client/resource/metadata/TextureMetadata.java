package net.minecraft.client.resource.metadata;

import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TextureMetadata implements ResourceMetadataSection {
    private final boolean blur;
    private final boolean clamp;
    private final List mipmaps;

    public TextureMetadata(boolean var1, boolean var2, List var3) {
        this.blur = var1;
        this.clamp = var2;
        this.mipmaps = var3;
    }

    public boolean hasBlur() {
        return this.blur;
    }

    public boolean isClamped() {
        return this.clamp;
    }

    public List getMipmaps() {
        return Collections.unmodifiableList(this.mipmaps);
    }
}

