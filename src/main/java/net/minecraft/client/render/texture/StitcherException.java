package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StitcherException extends RuntimeException {
    public StitcherException(TextureAtlasSprite textureAtlasSprite) {
        super(
            String.format(
                "Unable to fit: %s - size: %dx%d - Maybe try a lower resolution resourcepack?",
                textureAtlasSprite.getName(),
                textureAtlasSprite.getWidth(),
                textureAtlasSprite.getHeight()
            )
        );
    }
}

