package net.minecraft.client.resource.model;

import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.TextureCoordinates;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BakedElement {
    private final Vector3f from;
    private final Vector3f to;
    private final Direction normal;
    private final Direction blockFace;
    private final Direction face;
    private final boolean tint;
    private final boolean overlay;
    private final TextureCoordinates uv;
    private final float shade;

    public BakedElement(
        Direction var1, TextureCoordinates var2, Vector3f var3, Vector3f var4, float var5, boolean var6, boolean var7, Direction var8, Direction var9
    ) {
        this.from = var3;
        this.to = var4;
        this.tint = var6;
        this.overlay = var7;
        this.normal = var8;
        this.blockFace = var1;
        this.face = var9;
        this.shade = var5;
        this.uv = var2;
    }

    public final Direction getNormal() {
        return this.normal;
    }

    public final Direction getBlockFace() {
        return this.blockFace;
    }

    public final Direction getFace() {
        return this.face;
    }

    public final Vector3f getFrom() {
        return this.from;
    }

    public final Vector3f getTo() {
        return this.to;
    }

    public final TextureCoordinates getUv() {
        return this.uv;
    }

    public final float getShade() {
        return this.shade;
    }

    public boolean hasTint() {
        return this.tint;
    }

    public boolean isOverlay() {
        return this.overlay;
    }
}

