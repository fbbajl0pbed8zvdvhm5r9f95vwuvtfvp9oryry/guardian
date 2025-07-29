package net.minecraft.client.render.entity.animation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public record Keyframe(float timestamp, Vector3f preTarget, Vector3f postTarget, Transformation.Interpolation interpolation) {
    public Keyframe(float f, Vector3f vector3f, Transformation.Interpolation interpolation) {
        this(f, vector3f, vector3f, interpolation);
    }
}

