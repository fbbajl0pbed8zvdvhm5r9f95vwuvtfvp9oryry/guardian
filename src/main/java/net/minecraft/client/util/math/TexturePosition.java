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

    public TexturePosition(float var1, float var2, float var3, float var4, float var5) {
        this(Vec3d.fromXYZ(var1, var2, var3), var4, var5);
    }

    public TexturePosition withUv(float var1, float var2) {
        return new TexturePosition(this, var1, var2);
    }

    public TexturePosition(TexturePosition var1, float var2, float var3) {
        this.position = var1.position;
        this.u = var2;
        this.v = var3;
    }

    public TexturePosition(Vec3d var1, float var2, float var3) {
        this.position = var1;
        this.u = var2;
        this.v = var3;
    }
}

