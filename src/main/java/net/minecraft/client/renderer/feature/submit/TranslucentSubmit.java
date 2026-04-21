package net.minecraft.client.renderer.feature.submit;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;
import org.joml.Matrix4fc;

@Environment(EnvType.CLIENT)
public interface TranslucentSubmit extends SubmitNode {
    float distanceToCameraSq();

    static float computeDistanceToCameraSq(final Matrix4fc pose) {
        return Mth.lengthSquared(pose.m30(), pose.m31(), pose.m32());
    }
}

