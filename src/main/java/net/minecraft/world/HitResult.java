package net.minecraft.world;

import net.minecraft.util.math.Vec3d;

public abstract class HitResult {
    protected final Vec3d facePos;

    protected HitResult(Vec3d vec3d) {
        this.facePos = vec3d;
    }

    public abstract HitResult.Type getType();

    public Vec3d getFacePos() {
        return this.facePos;
    }

    public enum Type {
        MISS,
        BLOCK,
        ENTITY;
    }
}

