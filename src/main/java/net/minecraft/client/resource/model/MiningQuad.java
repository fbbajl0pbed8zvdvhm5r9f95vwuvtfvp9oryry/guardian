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
        super(Arrays.copyOf(bakedQuad.getVertices(), bakedQuad.getVertices().length), bakedQuad.tintIndex, FaceBakery.getFacing(bakedQuad.getVertices()));
        this.miningSprite = textureAtlasSprite;
        this.calculateTextureCoords();
    }

    private void calculateTextureCoords() {
        for (int i = 0; i < 4; i++) {
            this.calculateTextureCoords(i);
        }
    }

    private void calculateTextureCoords(int i) {
        int j = 7 * i;
        float f = Float.intBitsToFloat(this.vertices[j]);
        float g = Float.intBitsToFloat(this.vertices[j + 1]);
        float h = Float.intBitsToFloat(this.vertices[j + 2]);
        float k = 0.0F;
        float l = 0.0F;
        switch (this.face) {
            case DOWN:
                k = f * 16.0F;
                l = (1.0F - h) * 16.0F;
                break;
            case UP:
                k = f * 16.0F;
                l = h * 16.0F;
                break;
            case NORTH:
                k = (1.0F - f) * 16.0F;
                l = (1.0F - g) * 16.0F;
                break;
            case SOUTH:
                k = f * 16.0F;
                l = (1.0F - g) * 16.0F;
                break;
            case WEST:
                k = h * 16.0F;
                l = (1.0F - g) * 16.0F;
                break;
            case EAST:
                k = (1.0F - h) * 16.0F;
                l = (1.0F - g) * 16.0F;
        }

        this.vertices[j + 4] = Float.floatToRawIntBits(this.miningSprite.getU(k));
        this.vertices[j + 4 + 1] = Float.floatToRawIntBits(this.miningSprite.getV(l));
    }
}

