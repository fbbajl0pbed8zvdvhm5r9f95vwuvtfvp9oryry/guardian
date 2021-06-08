package com.mojang.blaze3d.vertex;

import com.google.common.collect.Queues;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;
import java.util.Deque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class PoseStack {
    private final Deque<PoseStack.Pose> poseStack = Util.make(Queues.newArrayDeque(), deque -> {
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.setIdentity();
        Matrix3f matrix3f = new Matrix3f();
        matrix3f.setIdentity();
        deque.add(new PoseStack.Pose(matrix4f, matrix3f));
    });

    public void translate(double x, double y, double z) {
        PoseStack.Pose pose = this.poseStack.getLast();
        pose.pose.multiplyWithTranslation((float)x, (float)y, (float)z);
    }

    public void scale(float x, float y, float z) {
        PoseStack.Pose pose = this.poseStack.getLast();
        pose.pose.multiply(Matrix4f.createScaleMatrix(x, y, z));
        if (x == y && y == z) {
            if (x > 0.0F) {
                return;
            }

            pose.normal.mul(-1.0F);
        }

        float f = 1.0F / x;
        float g = 1.0F / y;
        float h = 1.0F / z;
        float i = Mth.fastInvCubeRoot(f * g * h);
        pose.normal.mul(Matrix3f.createScaleMatrix(i * f, i * g, i * h));
    }

    public void mulPose(Quaternion quaternion) {
        PoseStack.Pose pose = this.poseStack.getLast();
        pose.pose.multiply(quaternion);
        pose.normal.mul(quaternion);
    }

    public void pushPose() {
        PoseStack.Pose pose = this.poseStack.getLast();
        this.poseStack.addLast(new PoseStack.Pose(pose.pose.copy(), pose.normal.copy()));
    }

    public void popPose() {
        this.poseStack.removeLast();
    }

    public PoseStack.Pose last() {
        return this.poseStack.getLast();
    }

    public boolean clear() {
        return this.poseStack.size() == 1;
    }

    public void setIdentity() {
        PoseStack.Pose pose = this.poseStack.getLast();
        pose.pose.setIdentity();
        pose.normal.setIdentity();
    }

    public void mulPoseMatrix(Matrix4f matrix) {
        this.poseStack.getLast().pose.multiply(matrix);
    }

    @Environment(EnvType.CLIENT)
    public static final class Pose {
        final Matrix4f pose;
        final Matrix3f normal;

        Pose(Matrix4f pose, Matrix3f normal) {
            this.pose = pose;
            this.normal = normal;
        }

        public Matrix4f pose() {
            return this.pose;
        }

        public Matrix3f normal() {
            return this.normal;
        }
    }
}

