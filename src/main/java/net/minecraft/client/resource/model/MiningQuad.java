package net.minecraft.client.resource.model;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.FaceBakery;
import net.minecraft.client.render.texture.TextureAtlasSprite;

@Environment(EnvType.CLIENT)
public class MiningQuad extends BakedQuad {
    private final TextureAtlasSprite miningSprite;

    public MiningQuad(BakedQuad bakedQuad, TextureAtlasSprite textureAtlasSprite) {
        super(
            Arrays.copyOf(bakedQuad.getVertices(), bakedQuad.getVertices().length),
            bakedQuad.tintIndex,
            FaceBakery.getFacing(bakedQuad.getVertices()),
            bakedQuad.getSprite()
        );
        this.miningSprite = textureAtlasSprite;
        this.calculateTextureCoords();
    }

    private void calculateTextureCoords() {
        for (int i = 0; i < 4; i++) {
            int j = 7 * i;
            this.vertices[j + 4] = Float.floatToRawIntBits(this.miningSprite.getU(this.sprite.normalizeU(Float.intBitsToFloat(this.vertices[j + 4]))));
            this.vertices[j + 4 + 1] = Float.floatToRawIntBits(this.miningSprite.getV(this.sprite.normalizeV(Float.intBitsToFloat(this.vertices[j + 4 + 1]))));
        }
    }
}

