package net.minecraft.client.render.texture;

import com.mojang.blaze3d.platform.NativeImage;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resource.Identifier;
import net.minecraft.util.LazySupplier;

@Environment(EnvType.CLIENT)
public final class MissingTextureAtlasSprite extends TextureAtlasSprite {
    private static final Identifier LOCATION = new Identifier("missingno");
    @Nullable
    private static DynamicTexture texture;
    private static final LazySupplier<NativeImage> IMAGE = new LazySupplier<>(() -> {
        NativeImage nativeImage = new NativeImage(16, 16, false);
        int i = -16777216;
        int j = -524040;

        for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
                if (k < 8 ^ l < 8) {
                    nativeImage.setPixelRGBA(l, k, -524040);
                } else {
                    nativeImage.setPixelRGBA(l, k, -16777216);
                }
            }
        }

        nativeImage.untrack();
        return nativeImage;
    });

    private MissingTextureAtlasSprite() {
        super(LOCATION, 16, 16);
        this.mainImage = new NativeImage[]{IMAGE.get()};
    }

    public static MissingTextureAtlasSprite getInstance() {
        return new MissingTextureAtlasSprite();
    }

    public static Identifier getLocation() {
        return LOCATION;
    }

    @Override
    public void clear() {
        for (int i = 1; i < this.mainImage.length; i++) {
            this.mainImage[i].close();
        }

        this.mainImage = new NativeImage[]{IMAGE.get()};
    }

    public static DynamicTexture getTexture() {
        if (texture == null) {
            texture = new DynamicTexture(IMAGE.get());
            Minecraft.getInstance().getTextureManager().register(LOCATION, texture);
        }

        return texture;
    }
}

