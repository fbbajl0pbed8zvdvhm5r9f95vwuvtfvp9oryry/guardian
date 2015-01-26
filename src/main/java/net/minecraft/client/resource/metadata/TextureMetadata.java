package net.minecraft.client.resource.metadata;

import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TextureMetadata implements ResourceMetadataSection {
    private final boolean blur;
    private final boolean clamp;
    private final List<Integer> mipmaps;

    public TextureMetadata(boolean bl, boolean bl2, List<Integer> list) {
        this.blur = bl;
        this.clamp = bl2;
        this.mipmaps = list;
    }

    public boolean hasBlur() {
        return this.blur;
    }

    public boolean isClamped() {
        return this.clamp;
    }

    public List<Integer> getMipmaps() {
        return Collections.unmodifiableList(this.mipmaps);
    }
}

