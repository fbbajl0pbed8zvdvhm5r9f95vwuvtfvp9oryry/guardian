package net.minecraft.client.render.texture;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public final class MissingTextureAtlasSprite extends TextureAtlasSprite {
    private static final Identifier LOCATION = new Identifier("missingno");
    @Nullable
    private static DynamicTexture texture;
    private static final NativeImage IMAGE = new NativeImage(16, 16, false);
    private static final MissingTextureAtlasSprite INSTANCE = Utils.make(() -> {
        MissingTextureAtlasSprite missingTextureAtlasSprite = new MissingTextureAtlasSprite();
        int i = -16777216;
        int j = -524040;

        for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
                if (k < 8 ^ l < 8) {
                    IMAGE.setPixelRGBA(l, k, -524040);
                } else {
                    IMAGE.setPixelRGBA(l, k, -16777216);
                }
            }
        }

        IMAGE.untrack();
        return missingTextureAtlasSprite;
    });

    private MissingTextureAtlasSprite() {
        super(LOCATION, 16, 16);
        this.mainImage = new NativeImage[1];
        this.mainImage[0] = IMAGE;
    }

    public static MissingTextureAtlasSprite getInstance() {
        return INSTANCE;
    }

    public static Identifier getLocation() {
        return LOCATION;
    }

    @Override
    public void clear() {
        for (int i = 1; i < this.mainImage.length; i++) {
            this.mainImage[i].close();
        }

        this.mainImage = new NativeImage[1];
        this.mainImage[0] = IMAGE;
    }

    public static DynamicTexture getTexture() {
        if (texture == null) {
            texture = new DynamicTexture(IMAGE);
            Minecraft.getInstance().getTextureManager().register(LOCATION, texture);
        }

        return texture;
    }
}

