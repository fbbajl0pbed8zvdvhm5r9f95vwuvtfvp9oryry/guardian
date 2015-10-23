package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BakedQuad {
    protected final int[] vertices;
    protected final int tintIndex;
    protected final Direction face;
    protected final TextureAtlasSprite sprite;

    public BakedQuad(int[] is, int i, Direction direction, TextureAtlasSprite textureAtlasSprite) {
        this.vertices = is;
        this.tintIndex = i;
        this.face = direction;
        this.sprite = textureAtlasSprite;
    }

    public TextureAtlasSprite getSprite() {
        return this.sprite;
    }

    public int[] getVertices() {
        return this.vertices;
    }

    public boolean hasTint() {
        return this.tintIndex != -1;
    }

    public int getTintIndex() {
        return this.tintIndex;
    }

    public Direction getFace() {
        return this.face;
    }
}

