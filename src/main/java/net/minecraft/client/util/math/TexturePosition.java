package net.minecraft.client.util.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;

/**
 * Encapsulates a position vector and the texture's u and v coordinates.
 */
@Environment(EnvType.CLIENT)
public class TexturePosition {
    public Vec3d position;
    /**
     * The texture's u value.
     */
    public float u;
    /**
     * The texture's v value.
     */
    public float v;

    public TexturePosition(float f, float g, float h, float i, float j) {
        this(new Vec3d(f, g, h), i, j);
    }

    public TexturePosition withUv(float u, float v) {
        return new TexturePosition(this, u, v);
    }

    public TexturePosition(TexturePosition texturePosition, float f, float g) {
        this.position = texturePosition.position;
        this.u = f;
        this.v = g;
    }

    public TexturePosition(Vec3d vec3d, float f, float g) {
        this.position = vec3d;
        this.u = f;
        this.v = g;
    }
}

