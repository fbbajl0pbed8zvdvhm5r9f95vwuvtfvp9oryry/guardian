package net.minecraft.client.texture;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public abstract class ReloadableTexture extends AbstractTexture {
    private final Identifier textureId;

    public ReloadableTexture(Identifier textureId) {
        this.textureId = textureId;
    }

    public Identifier getId() {
        return this.textureId;
    }

    public void reload(TextureContents contents) {
        boolean bl = contents.clamp();
        boolean bl2 = contents.blur();
        this.bilinear = bl2;

        try (NativeImage nativeImage = contents.image()) {
            this.load(nativeImage, bl2, bl);
        }
    }

    private void load(NativeImage nativeImage, boolean blur, boolean clamp) {
        this.field_56974 = new DrawableTexture(this.textureId::toString, TextureType.RGBA8, nativeImage.getWidth(), nativeImage.getHeight(), 1);
        this.setFilter(blur, false);
        this.setClamp(clamp);
        this.field_56974.replaceImage(nativeImage);
    }

    public abstract TextureContents loadContents(ResourceManager resourceManager) throws IOException;
}

