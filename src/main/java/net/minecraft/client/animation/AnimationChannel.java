package net.minecraft.client.animation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
public record AnimationChannel(AnimationChannel.Target target, Keyframe... keyframes) {
    @Environment(EnvType.CLIENT)
    public interface Interpolation {
        Vector3f apply(Vector3f animationVecCache, float keyframeDelta, Keyframe[] keyframes, int currentKeyframeIdx, int nextKeyframeIdx, float scale);
    }

    @Environment(EnvType.CLIENT)
    public static class Interpolations {
        public static final AnimationChannel.Interpolation LINEAR = (animationVecCache, keyframeDelta, keyframes, currentKeyframeIdx, nextKeyframeIdx, scale) -> {
            Vector3fc vector3fc = keyframes[currentKeyframeIdx].postTarget();
            Vector3fc vector3fc2 = keyframes[nextKeyframeIdx].preTarget();
            return vector3fc.lerp(vector3fc2, keyframeDelta, animationVecCache).mul(scale);
        };
        public static final AnimationChannel.Interpolation CATMULLROM = (animationVecCache, keyframeDelta, keyframes, currentKeyframeIdx, nextKeyframeIdx, scale) -> {
            Vector3fc vector3fc = keyframes[Math.max(0, currentKeyframeIdx - 1)].postTarget();
            Vector3fc vector3fc2 = keyframes[currentKeyframeIdx].postTarget();
            Vector3fc vector3fc3 = keyframes[nextKeyframeIdx].postTarget();
            Vector3fc vector3fc4 = keyframes[Math.min(keyframes.length - 1, nextKeyframeIdx + 1)].postTarget();
            animationVecCache.set(
                Mth.catmullrom(keyframeDelta, vector3fc.x(), vector3fc2.x(), vector3fc3.x(), vector3fc4.x()) * scale,
                Mth.catmullrom(keyframeDelta, vector3fc.y(), vector3fc2.y(), vector3fc3.y(), vector3fc4.y()) * scale,
                Mth.catmullrom(keyframeDelta, vector3fc.z(), vector3fc2.z(), vector3fc3.z(), vector3fc4.z()) * scale
            );
            return animationVecCache;
        };
    }

    @Environment(EnvType.CLIENT)
    public interface Target {
        void apply(ModelPart modelPart, Vector3f animationVector);
    }

    @Environment(EnvType.CLIENT)
    public static class Targets {
        public static final AnimationChannel.Target POSITION = ModelPart::offsetPos;
        public static final AnimationChannel.Target ROTATION = ModelPart::offsetRotation;
        public static final AnimationChannel.Target SCALE = ModelPart::offsetScale;
    }
}

