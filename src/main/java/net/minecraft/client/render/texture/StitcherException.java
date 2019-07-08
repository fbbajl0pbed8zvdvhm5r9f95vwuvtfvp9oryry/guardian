package net.minecraft.client.render.texture;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StitcherException extends RuntimeException {
    private final Collection<TextureAtlasSprite> f_09980149;

    public StitcherException(TextureAtlasSprite textureAtlasSprite, Collection<TextureAtlasSprite> collection) {
        super(
            String.format(
                "Unable to fit: %s - size: %dx%d - Maybe try a lower resolution resourcepack?",
                textureAtlasSprite.getName(),
                textureAtlasSprite.getWidth(),
                textureAtlasSprite.getHeight()
            )
        );
        this.f_09980149 = collection;
    }

    public Collection<TextureAtlasSprite> m_81292112() {
        return this.f_09980149;
    }
}

